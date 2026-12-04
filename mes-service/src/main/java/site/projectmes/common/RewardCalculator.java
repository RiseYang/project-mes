package site.projectmes.common;

import com.fasterxml.jackson.databind.JsonNode;

import java.math.BigDecimal;

public final class RewardCalculator {
    private RewardCalculator() {
    }

    public static BigDecimal manage(JsonNode rule, BigDecimal leaveDays, boolean absence, boolean mistake) {
        BigDecimal points = decimal(rule, "points", "0.02");
        BigDecimal maxLeave = decimal(rule, "leave_days_max", "1.5");
        boolean needAttendance = rule == null || !rule.has("no_absence") || rule.get("no_absence").asBoolean();
        boolean needClean = rule == null || !rule.has("no_mistake") || rule.get("no_mistake").asBoolean();
        if (needAttendance && absence) {
            return BigDecimal.ZERO;
        }
        if (needClean && mistake) {
            return BigDecimal.ZERO;
        }
        if (leaveDays.compareTo(maxLeave) > 0) {
            return BigDecimal.ZERO;
        }
        return points;
    }

    public static BigDecimal output(JsonNode rule, BigDecimal monthlyQty, BigDecimal leaveDays) {
        BigDecimal gate = decimal(rule, "monthly_qty", "11000");
        if (monthlyQty.compareTo(gate) < 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal points = decimal(rule, "points", "0.02");
        BigDecimal deduct = BigDecimal.ZERO;
        if (rule != null && rule.has("bands")) {
            for (JsonNode band : rule.get("bands")) {
                BigDecimal from = band.has("leave_from") && !band.get("leave_from").isNull()
                        ? band.get("leave_from").decimalValue() : BigDecimal.ZERO;
                boolean openEnd = !band.has("leave_to") || band.get("leave_to").isNull();
                BigDecimal to = openEnd ? null : band.get("leave_to").decimalValue();
                boolean hit = leaveDays.compareTo(from) >= 0 && (to == null || leaveDays.compareTo(to) <= 0);
                if (hit) {
                    deduct = band.get("deduct").decimalValue();
                }
            }
        } else if (leaveDays.compareTo(new BigDecimal("3")) >= 0) {
            deduct = new BigDecimal("0.02");
        } else if (leaveDays.compareTo(new BigDecimal("1.5")) >= 0) {
            deduct = new BigDecimal("0.01");
        }
        BigDecimal result = points.subtract(deduct);
        return result.signum() < 0 ? BigDecimal.ZERO : result;
    }

    private static BigDecimal decimal(JsonNode node, String field, String fallback) {
        if (node == null || !node.has(field) || node.get(field).isNull()) {
            return new BigDecimal(fallback);
        }
        return node.get(field).decimalValue();
    }
}
