import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatClient {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 5000;


        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader keyboard = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))
        ) {
            //메세지 입력 후 송신
//            String msg = keyboard.readLine();
//            out.println(msg);

            String readMsg;
            String nick;

            //닉네임 등록
            while(true) {
                System.out.print("Enter your nickname: ");
                out.println(keyboard.readLine());

                //닉네임 등록의 경우
                readMsg = in.readLine();
                if (readMsg.contains("ERR")) {
                    System.out.print("연결 재시도 ( Y | N )  ");
                    if(in.readLine().equalsIgnoreCase("Y")) continue;
                    else {
                        System.out.println("[클라이언트] 연결 종료");
                        out.println("N");
                        socket.close();
                    }
                } else {
                    System.out.println("[클라이언트] 연결 성공");
                    nick = readMsg.split(" ")[1];
                    break;
                }
            }

            String msg;
            while (true) {
                System.out.printf("[%s] 입력 : ", nick);
                msg = keyboard.readLine();
                if (msg == null) continue;  // EOF (Ctrl+D/Ctrl+Z)
                out.println(msg);

                String resp = in.readLine();
                System.out.println(resp);

                if ("exit".equalsIgnoreCase(resp.trim())) break;
            }
            System.out.println("disconnected");
        } catch (IOException e) {
            System.err.println("[Client] Error: " + e.getMessage());
        }
    }
}
