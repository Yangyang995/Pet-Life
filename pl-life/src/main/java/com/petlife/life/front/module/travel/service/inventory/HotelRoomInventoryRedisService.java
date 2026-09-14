package com.petlife.life.front.module.travel.service.inventory;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import com.petlife.life.front.module.travel.domain.entity.RoomInventoryEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * 房价日历库存 Redis 层：预缓存、Lua 原子扣减（含 CAS 期望值校验）、失败回滚。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HotelRoomInventoryRedisService {

    public static final String KEY_PREFIX = "hotel:inv:avail:";

    /** 缓存 TTL：避免冷 key 长期占用内存 */
    private static final Duration DEFAULT_TTL = Duration.ofDays(120);

    private final StringRedisTemplate stringRedisTemplate;

    private static final DefaultRedisScript<Long> BOOK_WITH_EXPECT_SCRIPT = new DefaultRedisScript<>();
    private static final DefaultRedisScript<Long> ROLLBACK_SCRIPT = new DefaultRedisScript<>();

    static {
        BOOK_WITH_EXPECT_SCRIPT.setResultType(Long.class);
        BOOK_WITH_EXPECT_SCRIPT.setScriptText("""
                local n = #KEYS
                local qty = tonumber(ARGV[1])
                if qty == nil or qty <= 0 then return -4 end
                local expectsStr = ARGV[2]
                if expectsStr == nil then return -6 end
                local expects = {}
                local ei = 1
                for s in string.gmatch(expectsStr, "[^,]+") do
                  expects[ei] = tonumber(s)
                  ei = ei + 1
                end
                if ei - 1 ~= n then return -6 end
                for i = 1, n do
                  local raw = redis.call('GET', KEYS[i])
                  if raw == false then return -3 end
                  local cur = tonumber(raw)
                  local exp = expects[i]
                  if cur == nil or exp == nil then return -2 end
                  if cur ~= exp then return -5 end
                  if cur < qty then return -1 end
                end
                for i = 1, n do
                  redis.call('DECRBY', KEYS[i], qty)
                end
                return 0
                """);

        ROLLBACK_SCRIPT.setResultType(Long.class);
        ROLLBACK_SCRIPT.setScriptText("""
                local qty = tonumber(ARGV[1])
                if qty == nil or qty <= 0 then return -4 end
                for i = 1, #KEYS do
                  redis.call('INCRBY', KEYS[i], qty)
                end
                return 0
                """);
    }

    public String buildKey(long hotelId, long roomTypeId, LocalDate saleDate) {
        return KEY_PREFIX + hotelId + ":" + roomTypeId + ":" + saleDate;
    }

    /**
     * 将单日可售库存写入 Redis（覆盖），用于预缓存或 DB 变更后的同步。
     */
    public void putAvailability(long hotelId, long roomTypeId, LocalDate saleDate, int availableCount) {
        String key = buildKey(hotelId, roomTypeId, saleDate);
        stringRedisTemplate.opsForValue().set(key, String.valueOf(availableCount), DEFAULT_TTL);
    }

    /**
     * Lua 原子扣减：每一日的当前值必须等于 expectedAvailabilities[i]（与 DB 快照一致，实现 CAS 语义）。
     *
     * @return 0 成功；-1 任一日库存不足；-2 数据非数字；-3 key 不存在；-5 CAS 不一致；-6 参数个数错误
     */
    public long tryDecrementStay(List<String> keys, int qty, int[] expectedAvailabilities) {
        if (keys.isEmpty() || expectedAvailabilities == null || expectedAvailabilities.length != keys.size()) {
            return -6;
        }
        StringBuilder expJoined = new StringBuilder();
        for (int i = 0; i < expectedAvailabilities.length; i++) {
            if (i > 0) {
                expJoined.append(',');
            }
            expJoined.append(expectedAvailabilities[i]);
        }
        Long r = stringRedisTemplate.execute(
                BOOK_WITH_EXPECT_SCRIPT,
                keys,
                String.valueOf(qty),
                expJoined.toString());
        return r == null ? -2 : r;
    }

    public void rollbackDecrement(List<String> keys, int qty) {
        if (keys.isEmpty()) {
            return;
        }
        stringRedisTemplate.execute(ROLLBACK_SCRIPT, keys, String.valueOf(qty));
    }

    /** 预订成功后写库失败时，按入住区间回滚 Redis 扣减（DB 由事务回滚）。 */
    public void rollbackStay(long hotelId, long roomTypeId, LocalDate checkIn, LocalDate checkOutExclusive, int roomQty) {
        if (roomQty <= 0 || checkIn == null || checkOutExclusive == null || !checkOutExclusive.isAfter(checkIn)) {
            return;
        }
        List<String> keys = new ArrayList<>();
        for (LocalDate d = checkIn; d.isBefore(checkOutExclusive); d = d.plusDays(1)) {
            keys.add(buildKey(hotelId, roomTypeId, d));
        }
        rollbackDecrement(keys, roomQty);
    }

    /** 将区间内 DB 行同步到 Redis（可售=0 若停售） */
    public void syncRangeFromEntities(List<RoomInventoryEntity> rows) {
        if (rows == null) {
            return;
        }
        for (RoomInventoryEntity row : rows) {
            if (row.getHotelId() == null || row.getRoomTypeId() == null || row.getSaleDate() == null) {
                continue;
            }
            int avail = row.getAvailableCount() == null ? 0 : row.getAvailableCount();
            if (row.getStatus() == null || row.getStatus() != 1) {
                avail = 0;
            }
            putAvailability(row.getHotelId(), row.getRoomTypeId(), row.getSaleDate(), avail);
        }
    }

}
