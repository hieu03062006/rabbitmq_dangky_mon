package com.dangky;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.MessageProperties;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Chuong trinh 1: Dang ky mon hoc (Producer)
 * - Gui thong bao khi sinh vien dang ky mon moi
 * - Luu lich su de co the gui lai thong bao cu (giu nguyen maThongBao)
 */
public class DangKyProducer {

    public static void main(String[] args) {
        List<ThongBaoDangKy> lichSu = new ArrayList<>();

        try (Connection connection = RabbitConfig.createConnection();
             Channel channel = connection.createChannel();
             Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {

            channel.exchangeDeclare(RabbitConfig.EXCHANGE_NAME, BuiltinExchangeType.FANOUT, true);
            System.out.println("=== CHUONG TRINH DANG KY MON (PRODUCER) ===");
            System.out.println("Da ket noi RabbitMQ -> Exchange: " + RabbitConfig.EXCHANGE_NAME);

            while (true) {
                System.out.println("\n--- MENU ---");
                System.out.println("1. Dang ky mon moi");
                System.out.println("2. Gui lai thong bao cu");
                System.out.println("3. Xem lich su thong bao da gui");
                System.out.println("0. Thoat");
                System.out.print("Chon chuc nang: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1" -> {
                        System.out.print("Nhap ma sinh vien (vd: SV001): ");
                        String maSV = scanner.nextLine().trim();

                        System.out.print("Nhap ma mon (vd: IT001): ");
                        String maMon = scanner.nextLine().trim();

                        int soTinChi = nhapSoTinChi(scanner);

                        ThongBaoDangKy tb = new ThongBaoDangKy(maSV, maMon, soTinChi);
                        guiThongBao(channel, tb);
                        lichSu.add(tb);
                        System.out.println(">> Da gui thong bao moi: " + tb);
                    }
                    case "2" -> {
                        if (lichSu.isEmpty()) {
                            System.out.println("Chua co thong bao nao trong lich su.");
                            break;
                        }
                        inLichSu(lichSu);
                        System.out.print("Chon so thu tu thong bao muon gui lai (1-" + lichSu.size() + "): ");
                        try {
                            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
                            if (idx < 0 || idx >= lichSu.size()) {
                                System.out.println("So thu tu khong hop le!");
                            } else {
                                ThongBaoDangKy tbCu = lichSu.get(idx);
                                guiThongBao(channel, tbCu);
                                System.out.println(">> Da GUI LAI thong bao cu: " + tbCu);
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Vui long nhap mot so nguyen!");
                        }
                    }
                    case "3" -> {
                        if (lichSu.isEmpty()) {
                            System.out.println("Chua co thong bao nao.");
                        } else {
                            inLichSu(lichSu);
                        }
                    }
                    case "0" -> {
                        System.out.println("Da thoat chuong trinh Dang ky.");
                        return;
                    }
                    default -> System.out.println("Lua chon khong hop le!");
                }
            }
        } catch (Exception e) {
            System.err.println("Loi ket noi RabbitMQ: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static int nhapSoTinChi(Scanner scanner) {
        while (true) {
            System.out.print("Nhap so tin chi (vd: 3): ");
            try {
                int tc = Integer.parseInt(scanner.nextLine().trim());
                if (tc > 0) {
                    return tc;
                }
                System.out.println("So tin chi phai lon hon 0!");
            } catch (NumberFormatException e) {
                System.out.println("Vui long nhap so nguyen hop le!");
            }
        }
    }

    private static void inLichSu(List<ThongBaoDangKy> lichSu) {
        System.out.println("\nDanh sach thong bao da gui:");
        for (int i = 0; i < lichSu.size(); i++) {
            System.out.printf("  %d. %s%n", i + 1, lichSu.get(i));
        }
    }

    private static void guiThongBao(Channel channel, ThongBaoDangKy tb) throws Exception {
        byte[] body = tb.toJson().getBytes(StandardCharsets.UTF_8);
        channel.basicPublish(
                RabbitConfig.EXCHANGE_NAME,
                "",
                MessageProperties.PERSISTENT_TEXT_PLAIN,
                body
        );
    }
}
