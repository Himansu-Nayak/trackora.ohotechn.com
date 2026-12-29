package com.ohotech.trackora.trackora_api.billing.controller;

import com.ohotech.trackora.trackora_api.billing.entity.PaymentWebhookEvent;
import com.ohotech.trackora.trackora_api.billing.repository.PaymentWebhookEventRepository;
import com.ohotech.trackora.trackora_api.common.exception.UnauthorizedException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentWebhookControllerTest {

    private static final String SECRET = "test-webhook-secret-32-chars-minimum";

    @Test
    void shouldRejectInvalidSignature() {
        PaymentWebhookEventRepository repo = mock(PaymentWebhookEventRepository.class);
        PaymentWebhookController controller = new PaymentWebhookController(
                repo,
                JsonMapper.builder().build(),
                SECRET
        );

        assertThrows(
                UnauthorizedException.class,
                () -> controller.handlePaymentWebhook("bad-sig", "{\"eventId\":\"evt-1\"}")
        );
    }

    @Test
    void shouldAcceptValidHmacSignatureAndIgnoreDuplicates() throws Exception {
        PaymentWebhookEventRepository repo = mock(PaymentWebhookEventRepository.class);
        when(repo.existsByEventId("evt-100")).thenReturn(false).thenReturn(true);
        when(repo.save(any(PaymentWebhookEvent.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentWebhookController controller = new PaymentWebhookController(
                repo,
                JsonMapper.builder().build(),
                SECRET
        );

        String payload = "{\"eventId\":\"evt-100\",\"gateway\":\"TEST_GW\",\"invoiceNumber\":\"TRK-INV-1\",\"status\":\"VERIFIED\"}";
        String sig = sign(payload, SECRET);

        var first = controller.handlePaymentWebhook(sig, payload);
        assertEquals("RECORDED", first.getBody().get("status"));

        var duplicate = controller.handlePaymentWebhook(sig, payload);
        assertEquals("DUPLICATE_IGNORED", duplicate.getBody().get("status"));
    }

    private String sign(String payload, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
    }
}
