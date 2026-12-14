package com.dangky;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Chuong trinh 2: Email (Consumer)
 * - Nhan thong bao dang ky mon va in "Da gui email cho SV..."
 * - Ho tro tuy chon --dedup (hoac doi CHECK_DUPLICATE = true) de chong xu ly trung lap
 */
public class EmailConsumer {

    // Doi thanh true (hoac chay voi tham so --dedup) neu muon bo qua thong bao bi gui lai
    private static final boolean CHECK_DUPLICATE = false;

    public static void main(String[] args) throws Exception {
        boolean dedup = CHECK_DUPLICATE || Arrays.asList(args).contains("--dedup");
        Set<String> daXuLy = new HashSet<>();

        Connection connection = RabbitConfig.createConnection();
        Channel channel = connection.createChannel();

        channel.exchangeDeclare(RabbitConfig.EXCHANGE_NAME, BuiltinExchangeType.FANOUT, true);
        channel.queueDeclare(RabbitConfig.QUEUE_EMAIL, true, false, false, null);
        channel.queueBind(RabbitConfig.QUEUE_EMAIL, RabbitConfig.EXCHANGE_NAME, "");

        System.out.println("=== DICH VU EMAIL (CONSUMER) ===");
        System.out.println("Dang lang nghe queue: " + RabbitConfig.QUEUE_EMAIL + " | Chong trung lap: " + dedup);

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String json = new String(delivery.getBody(), StandardCharsets.UTF_8);
            ThongBaoDangKy tb = ThongBaoDangKy.fromJson(json);

            if (dedup && !daXuLy.add(tb.getMaThongBao())) {
                System.out.printf("[BO QUA TRUNG LAP] Ma TB: %s (SV %s - Mon %s)%n",
                        tb.getMaThongBao(), tb.getMaSinhVien(), tb.getMaMon());
            } else {
                System.out.printf("Đã gửi email cho SV %s: Đăng ký thành công môn %s (%d tín chỉ) [Mã TB: %s]%n",
                        tb.getMaSinhVien(), tb.getMaMon(), tb.getSoTinChi(), tb.getMaThongBao());
            }

            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        };

        channel.basicConsume(RabbitConfig.QUEUE_EMAIL, false, deliverCallback, consumerTag -> {});
    }
}
