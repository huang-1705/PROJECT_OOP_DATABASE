package vn.nhom.thuexe.repository;

import vn.nhom.thuexe.model.HopDong;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/** Repository tạm trong RAM; dữ liệu mất khi ứng dụng kết thúc. */
public class KhoHopDongTrongBoNho {
    private final Map<Long, HopDong> hopDongs = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong(1000);

    public long capMaHopDong() {
        return sequence.incrementAndGet();
    }

    public synchronized void them(HopDong hopDong) {
        Objects.requireNonNull(hopDong);
        if (hopDongs.putIfAbsent(hopDong.getMaHopDong(), hopDong) != null) {
            throw new IllegalArgumentException("Mã hợp đồng đã tồn tại");
        }
    }

    public synchronized Optional<HopDong> tim(long maHopDong) {
        return Optional.ofNullable(hopDongs.get(maHopDong));
    }

    public synchronized List<HopDong> tatCa() {
        return List.copyOf(hopDongs.values());
    }
}
