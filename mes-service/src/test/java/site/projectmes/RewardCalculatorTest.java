package site.projectmes;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import site.projectmes.common.Codes;
import site.projectmes.common.RewardCalculator;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RewardCalculatorTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void manageAndOutputFollowTheRuleCard() throws Exception {
        var manage = mapper.readTree("{\"points\":0.02,\"no_absence\":true,\"no_mistake\":true,\"leave_days_max\":1.5}");
        var output = mapper.readTree("{\"bands\":[{\"deduct\":0,\"leave_to\":1.0,\"leave_from\":0.5},{\"deduct\":0.01,\"leave_to\":2.5,\"leave_from\":1.5},{\"deduct\":0.02,\"leave_to\":null,\"leave_from\":3.0}],\"points\":0.02,\"monthly_qty\":11000}");
        assertEquals(0, RewardCalculator.manage(manage, new BigDecimal("1.5"), false, false).compareTo(new BigDecimal("0.02")));
        assertEquals(0, RewardCalculator.manage(manage, new BigDecimal("1.6"), false, false).compareTo(BigDecimal.ZERO));
        assertEquals(0, RewardCalculator.output(output, new BigDecimal("10999"), BigDecimal.ZERO).compareTo(BigDecimal.ZERO));
        assertEquals(0, RewardCalculator.output(output, new BigDecimal("11000"), new BigDecimal("0.8")).compareTo(new BigDecimal("0.02")));
        assertEquals(0, RewardCalculator.output(output, new BigDecimal("11000"), new BigDecimal("2")).compareTo(new BigDecimal("0.01")));
        assertEquals(0, RewardCalculator.output(output, new BigDecimal("11000"), new BigDecimal("3")).compareTo(BigDecimal.ZERO));
    }

    @Test
    void serialPadsToFourDigits() {
        assertEquals("2946NO.455", Codes.normalizeSerial("2946NO.455"));
        assertEquals("0046NO.455", Codes.normalizeSerial("46NO.455"));
    }
}
