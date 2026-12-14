package com.dangky;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.DeliverCallback;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Chuong trinh 4: Thoi khoa bieu (Consumer)
 * - Them mon vao danh sach mon cua sinh vien va in danh sach mon
 * - Ho tro tuy chon --dedup (hoac doi CHECK_DUPLICATE = true) de chong them trung lap
 */
public class ThoiKhoaBieuConsumer {

    // Doi thanh true (hoac chay voi tham so --dedup) neu muon bo qua thong bao bi gui lai
    private static final boolean CHECK_DUPLICATE = false;

    public static void main(String[] args) throws Exception {
        boolean dedup = CHECK_DUPLICATE || Arrays.asList(args).contains("--dedup");
        Set<String> daXuLy = new HashSet<>();
        Map<String, List<String>> dsMonTheoSV = new HashMap<>();

        Connection connection = RabbitConfig.createConnection();
        Channel channel = connection.createChannel();

        channel.exchangeDeclare(RabbitConfig.EXCHANGE_NAME, BuiltinExchangeType.FANOUT, true);
        channel.queueDeclare(RabbitConfig.QUEUE_THOI_KHOA_BIEU, true, false, false, null);
        channel.queueBind(RabbitConfig.QUEUE_THOI_KHOA_BIEU, RabbitConfig.EXCHANGE_NAME, "");

        System.out.println("=== DICH VU THOI KHOA BIEU (CONSUMER) ===");
        System.out.println("Dang lang nghe queue: " + RabbitConfig.QUEUE_THOI_KHOA_BIEU + " | Chong trung lap: " + dedup);

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String json = new String(delivery.getBody(), StandardCharsets.UTF_8);
            ThongBaoDangKy tb = ThongBaoDangKy.fromJson(json);

            if (dedup && !daXuLy.add(tb.getMaThongBao())) {
                System.out.printf("[BO QUA TRUNG LAP] Ma TB: %s (SV %s - Mon %s)%n",
                        tb.getMaThongBao(), tb.getMaSinhVien(), tb.getMaMon());
            } else {
                List<String> dsMon = dsMonTheoSV.computeIfAbsent(tb.getMaSinhVien(), k -> new ArrayList<>());
                dsMon.add(tb.getMaMon() + " (" + tb.getSoTinChi() + " TC)");

                System.out.printf("SV %s | Da them mon %s => Danh sach mon hien tai: %s [Ma TB: %s]%n",
                        tb.getMaSinhVien(),
                        tb.getMaMon(),
                        dsMon,
                        tb.getMaThongBao());
            }

            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        };

        channel.basicConsume(RabbitConfig.QUEUE_THOI_KHOA_BIEU, false, deliverCallback, consumerTag -> {});
    }
}
