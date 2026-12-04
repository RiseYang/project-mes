package site.projectmes.common;

import lombok.Data;

@Data
public class R<T> {
    private int code;
    private String message;
    private T data;

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.code = 0;
        r.message = "ok";
        r.data = data;
        return r;
    }

    public static R<Void> fail(String message) {
        R<Void> r = new R<>();
        r.code = 1;
        r.message = message;
        return r;
    }
}
