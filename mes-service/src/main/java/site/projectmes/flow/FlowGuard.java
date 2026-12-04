package site.projectmes.flow;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

/** 不依赖数据库的状态和拦截规则，验收测试直接调用这里。 */
public final class FlowGuard {
    public static final BigDecimal CUT_TOLERANCE = new BigDecimal("0.03");
    public static final Set<String> CONFIRM_ROLES = Set.of("PURCHASE", "PROCESS", "PRODUCTION");

    private FlowGuard() {
    }

    public static void publish(boolean techPackReady, boolean fabricReady, Set<String> confirms) {
        if (!techPackReady) {
            throw new IllegalStateException("没有技术资料包时不能发布生产订单");
        }
        if (!fabricReady) {
            throw new IllegalStateException("面料库存不足时不能开始生产");
        }
        if (!confirms.containsAll(CONFIRM_ROLES)) {
            throw new IllegalStateException("采购、工艺、生产三方确认后才能发布");
        }
    }

    public static void purchase(boolean bomReady) {
        if (!bomReady) {
            throw new IllegalStateException("没有 BOM 时不能生成采购任务");
        }
    }

    public static void startProduction(boolean fabricReady) {
        if (!fabricReady) {
            throw new IllegalStateException("面料库存不足时不能开始生产");
        }
    }

    public static void nextControl(boolean previousFinished) {
        if (!previousFinished) {
            throw new IllegalStateException("未完成上一控制点时不能进入下一控制点");
        }
    }

    public static void inbound(boolean finalPassed, boolean identityMatch, boolean thirdPartyOk) {
        if (!finalPassed) {
            throw new IllegalStateException("未通过质检时不能入库");
        }
        if (!identityMatch) {
            throw new IllegalStateException("RFID、订单、生产单、数量或尺码不一致，不能入库");
        }
        if (!thirdPartyOk) {
            throw new IllegalStateException("第三方检验未合格，不能入库");
        }
    }

    public static void bindRfid(boolean tagUsed, boolean serialUsed) {
        if (tagUsed || serialUsed) {
            throw new IllegalStateException("RFID 或流水号不能重复绑定");
        }
    }

    public static void closeOrder(boolean openRework) {
        if (openRework) {
            throw new IllegalStateException("返工未完成时不能关闭订单");
        }
    }

    public static void ship(BigDecimal qty, BigDecimal stocked, BigDecimal shipped) {
        BigDecimal left = stocked.subtract(shipped);
        if (qty.signum() <= 0 || qty.compareTo(left) > 0) {
            throw new IllegalStateException("发货数量不能超过合格入库数量");
        }
    }

    public static boolean cutWithinTolerance(BigDecimal orderQty, BigDecimal actualQty, BigDecimal tolerance) {
        if (orderQty == null || orderQty.signum() == 0) {
            return false;
        }
        BigDecimal diff = actualQty.subtract(orderQty).abs();
        BigDecimal limit = orderQty.multiply(tolerance == null ? CUT_TOLERANCE : tolerance);
        return diff.compareTo(limit) <= 0;
    }

    public static BigDecimal buyQty(BigDecimal usage, BigDecimal pieceQty, BigDecimal stock) {
        BigDecimal need = usage.multiply(pieceQty).setScale(3, RoundingMode.HALF_UP);
        BigDecimal gap = need.subtract(stock == null ? BigDecimal.ZERO : stock);
        return gap.signum() > 0 ? gap : BigDecimal.ZERO;
    }
}
