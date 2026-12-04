package site.projectmes.common;

public final class EmpHolder {
    private static final ThreadLocal<Long> ID = new ThreadLocal<>();

    private EmpHolder() {
    }

    public static void set(Long id) {
        ID.set(id);
    }

    public static Long get() {
        return ID.get();
    }

    public static void clear() {
        ID.remove();
    }
}
