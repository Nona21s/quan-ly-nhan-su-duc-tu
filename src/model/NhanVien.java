package model;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class NhanVien extends Person {
    private String trangThai;
    private String viTri;
    private Date ngayVaoLam;
    private NgayCong ngayCong;
    private final List<TrinhDo> trinhDos = new ArrayList<>();
    private final List<ChucVu> lichSuChucVu = new ArrayList<>();

    public NhanVien() {
        super();
    }

    public NhanVien(String fullName, java.util.Date birthDate, String soDT,
            Boolean gioiTinh, String id, String trangThai, String viTri, String queQuan) {
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.soDT = soDT;
        this.gioiTinh = gioiTinh;
        this.id = id;
        this.trangThai = trangThai;
        this.viTri = viTri;
        this.queQuan = queQuan;
    }

    public NhanVien(String fullName, java.util.Date birthDate, String soDT,
            Boolean gioiTinh, String id, String trangThai, String viTri, String queQuan,
            NgayCong ngayCong) {
        this(fullName, birthDate, soDT, gioiTinh, id, trangThai, viTri, queQuan);
        setNgayCong(ngayCong);
    }

    public NhanVien(String fullName, java.util.Date birthDate, String soDT,
            Boolean gioiTinh, String id, String trangThai, String viTri, String queQuan,
            Date ngayVaoLam, NgayCong ngayCong) {
        this(fullName, birthDate, soDT, gioiTinh, id, trangThai, viTri, queQuan, ngayCong);
        this.ngayVaoLam = ngayVaoLam;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getViTri() {
        return viTri;
    }

    public void setViTri(String viTri) {
        this.viTri = viTri;
    }

    public Date getNgayVaoLam() {
        return ngayVaoLam;
    }

    public void setNgayVaoLam(Date ngayVaoLam) {
        this.ngayVaoLam = ngayVaoLam;
    }

    public NgayCong getNgayCong() {
        return ngayCong;
    }

    public void setNgayCong(NgayCong ngayCong) {
        if (ngayCong != null) {
            double soNgayDaLam = ngayCong.getSoNgayDaLam();
            double soNgayChuan = ngayCong.getSoNgayChuan();
            if (!Double.isFinite(soNgayDaLam) || !Double.isFinite(soNgayChuan)
                    || soNgayDaLam < 0 || soNgayChuan <= 0 || soNgayDaLam > soNgayChuan) {
                throw new IllegalArgumentException("Số ngày công không hợp lệ.");
            }
        }
        this.ngayCong = ngayCong;
        if (ngayCong != null && ngayCong.getNhanVien() != this) {
            ngayCong.setNhanVien(this);
        }
    }

    public List<TrinhDo> getTrinhDos() {
        return trinhDos;
    }

    public List<ChucVu> getLichSuChucVu() {
        return lichSuChucVu;
    }

    public void validateChucVu(ChucVu chucVu, ChucVu excluded) {
        if (chucVu == null || chucVu.getTenChucVu() == null
                || chucVu.getTenChucVu().trim().isEmpty()) {
            throw new IllegalArgumentException("Tên chức vụ không được để trống.");
        }
        Date ngayNhan = chucVu.getNgayNhan();
        Date ngayKetThuc = chucVu.getNgayKetthuc();
        if (ngayNhan == null) {
            throw new IllegalArgumentException("Ngày nhận chức không được để trống.");
        }
        if (ngayKetThuc != null && ngayKetThuc.before(ngayNhan)) {
            throw new IllegalArgumentException("Ngày kết thúc không được trước ngày nhận.");
        }
        if (hasOverlappingChucVu(ngayNhan, ngayKetThuc, excluded)) {
            throw new IllegalArgumentException("Khoảng thời gian chức vụ bị chồng lấn.");
        }
    }

    public void themChucVu(ChucVu chucVu) {
        ChucVu chucVuCuMo = lichSuChucVu.isEmpty()
                ? null : lichSuChucVu.get(lichSuChucVu.size() - 1);
        if (chucVuCuMo != null && chucVuCuMo.getNgayKetthuc() == null
                && chucVuCuMo.getNgayNhan() != null
                && chucVu.getNgayNhan() != null
                && chucVu.getNgayNhan().before(chucVuCuMo.getNgayNhan())) {
            throw new IllegalArgumentException(
                    "Ngày nhận chức mới không được trước ngày nhận của chức vụ gần nhất.");
        }
        ChucVu excluded = chucVuCuMo != null && chucVuCuMo.getNgayKetthuc() == null
                ? chucVuCuMo : null;
        validateChucVu(chucVu, excluded);
        if (excluded != null) {
            excluded.setNgayKetthuc(chucVu.getNgayNhan());
        }
        lichSuChucVu.add(chucVu);
        capNhatViTriTheoChucVuHienTai();
    }

    public boolean hasOverlappingChucVu(Date ngayNhan, Date ngayKetThuc, ChucVu excluded) {
        if (ngayNhan == null || (ngayKetThuc != null && ngayKetThuc.before(ngayNhan))) {
            throw new IllegalArgumentException("Khoảng chức vụ không hợp lệ.");
        }
        if (ngayKetThuc != null && ngayNhan.equals(ngayKetThuc)) {
            return false;
        }
        for (ChucVu existing : lichSuChucVu) {
            if (existing == excluded || existing.getNgayNhan() == null) {
                continue;
            }
            Date existingStart = existing.getNgayNhan();
            Date existingEnd = existing.getNgayKetthuc();
            if (existingEnd != null && !existingStart.before(existingEnd)) {
                continue;
            }
            boolean startsBeforeExistingEnds = existingEnd == null || ngayNhan.before(existingEnd);
            boolean existingStartsBeforeEnd = ngayKetThuc == null || existingStart.before(ngayKetThuc);
            if (startsBeforeExistingEnds && existingStartsBeforeEnd) {
                return true;
            }
        }
        return false;
    }

    public void capNhatViTriTheoChucVuHienTai() {
        ChucVu chucVuHienTai = findChucVuHienTai();
        if (chucVuHienTai != null) {
            setViTri(chucVuHienTai.getTenChucVu());
        }
    }

    public void xoaChucVuVaCapNhatViTri(ChucVu chucVu) {
        if (lichSuChucVu.remove(chucVu)) {
            ChucVu chucVuHienTai = findChucVuHienTai();
            setViTri(chucVuHienTai == null ? null : chucVuHienTai.getTenChucVu());
        }
    }

    private ChucVu findChucVuHienTai() {
        Date homNay = boGio(new Date());
        ChucVu chucVuGanNhat = null;
        for (ChucVu chucVu : lichSuChucVu) {
            Date ngayNhan = chucVu.getNgayNhan();
            Date ngayKetThuc = chucVu.getNgayKetthuc();
            if (ngayNhan == null || boGio(ngayNhan).after(homNay)
                    || (ngayKetThuc != null && !boGio(ngayKetThuc).after(homNay))) {
                continue;
            }
            if (chucVuGanNhat == null || ngayNhan.after(chucVuGanNhat.getNgayNhan())) {
                chucVuGanNhat = chucVu;
            }
        }
        return chucVuGanNhat;
    }

    private Date boGio(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }
}
