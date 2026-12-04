package site.projectmes;

import org.junit.jupiter.api.Test;
import site.projectmes.flow.FlowGuard;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlowGuardTest {
    @Test
    void blocksPublishWithoutTechPackFabricOrConfirms() {
        assertThrows(IllegalStateException.class, () -> FlowGuard.publish(false, true, FlowGuard.CONFIRM_ROLES));
        assertThrows(IllegalStateException.class, () -> FlowGuard.publish(true, false, FlowGuard.CONFIRM_ROLES));
        assertThrows(IllegalStateException.class, () -> FlowGuard.publish(true, true, Set.of("PURCHASE")));
        FlowGuard.publish(true, true, FlowGuard.CONFIRM_ROLES);
    }

    @Test
    void blocksPurchaseWithoutBomAndStartWithoutFabric() {
        assertThrows(IllegalStateException.class, () -> FlowGuard.purchase(false));
        assertThrows(IllegalStateException.class, () -> FlowGuard.startProduction(false));
    }

    @Test
    void blocksSkippingControlPointAndFailedQcInbound() {
        assertThrows(IllegalStateException.class, () -> FlowGuard.nextControl(false));
        assertThrows(IllegalStateException.class, () -> FlowGuard.inbound(false, true, true));
        assertThrows(IllegalStateException.class, () -> FlowGuard.inbound(true, false, true));
        assertThrows(IllegalStateException.class, () -> FlowGuard.inbound(true, true, false));
    }

    @Test
    void blocksDuplicateRfidOpenReworkAndOverShip() {
        assertThrows(IllegalStateException.class, () -> FlowGuard.bindRfid(true, false));
        assertThrows(IllegalStateException.class, () -> FlowGuard.bindRfid(false, true));
        assertThrows(IllegalStateException.class, () -> FlowGuard.closeOrder(true));
        assertThrows(IllegalStateException.class, () -> FlowGuard.ship(new BigDecimal("11"), new BigDecimal("10"), BigDecimal.ZERO));
        FlowGuard.ship(new BigDecimal("4"), new BigDecimal("10"), new BigDecimal("6"));
    }

    @Test
    void cutToleranceAndPurchaseGap() {
        assertTrue(FlowGuard.cutWithinTolerance(new BigDecimal("100"), new BigDecimal("103"), FlowGuard.CUT_TOLERANCE));
        assertEquals(new BigDecimal("4.000"), FlowGuard.buyQty(new BigDecimal("2"), new BigDecimal("5"), new BigDecimal("6")));
        assertEquals(0, FlowGuard.buyQty(new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("5")).signum());
    }
}
