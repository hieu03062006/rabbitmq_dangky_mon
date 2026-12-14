package com.dangky;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Chuong trinh 3: Hoc phi (Consumer)
 * - Cong (so tin chi x don gia tu chon) cho tung sinh vien va in tong tien
 * - Ho tro tuy chon --dedup (hoac doi CHECK_DUPLICATE = true) de chong cong trung lap
 */
public class HocPhiConsumer {

    // Don gia tu chon: 500,000 VND / tin chi
    private static final long DON_GIA_TIN_CHI = 500_000L;

    // Doi thanh true (hoac chay voi tham so --dedup) neu muon bo qua thong bao bi gui lai
    private static final boolean CHECK_DUPLICATE = false;

    public static void main(String[] args) throws Exception {
        boolean dedup = CHECK_DUPLICATE || Arrays.asList(args).contains("--dedup");
        Set<String> daXuLy = new HashSet<>();
        Map<String, Long> tongTienTheoSV = new HashMap<>();
        NumberFormat nf = NumberFormat.getInstance(Locale.US);

        Connection connection = RabbitConfig.createConnection();
        Channel channel = connection.createChannel();

        channel.exchangeDeclare(RabbitConfig.EXCHANGE_NAME, BuiltinExchangeType.FANOUT, true);
        channel.queueDeclare(RabbitConfig.QUEUE_HOC_PHI, true, false, false, null);
        channel.queueBind(RabbitConfig.QUEUE_HOC_PHI, RabbitConfig.EXCHANGE_NAME, "");

        System.out.println("=== DICH VU HOC PHI (CONSUMER) ===");
        System.out.println("Don gia: " + nf.format(DON_GIA_TIN_CHI) + " VND/tin chi");
        System.out.println("Dang lang nghe queue: " + RabbitConfig.QUEUE_HOC_PHI + " | Chong trung lap: " + dedup);

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String json = new String(delivery.getBody(), StandardCharsets.UTF_8);
            ThongBaoDangKy tb = ThongBaoDangKy.fromJson(json);

            if (dedup && !daXuLy.add(tb.getMaThongBao())) {
                System.out.printf("[BO QUA TRUNG LAP] Ma TB: %s (SV %s - Mon %s)%n",
                        tb.getMaThongBao(), tb.getMaSinhVien(), tb.getMaMon());
            } else {
                long tienMon = tb.getSoTinChi() * DON_GIA_TIN_CHI;
                long tongMoi = tongTienTheoSV.getOrDefault(tb.getMaSinhVien(), 0L) + tienMon;
                tongTienTheoSV.put(tb.getMaSinhVien(), tongMoi);

                System.out.printf("SV %s | +%s (%d TC x %s = %s VND) => TONG HOC PHI: %s VND [Ma TB: %s]%n",
                        tb.getMaSinhVien(),
                        tb.getMaMon(),
                        tb.getSoTinChi(),
                        nf.format(DON_GIA_TIN_CHI),
                        nf.format(tienMon),
                        nf.format(tongMoi),
                        tb.getMaThongBao());
            }

            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        };

        channel.basicConsume(RabbitConfig.QUEUE_HOC_PHI, false, deliverCallback, consumerTag -> {});
    }
}
