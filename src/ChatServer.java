import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatServer {
    private static final int PORT = 5000;
    private static final ExecutorService POOL = Executors.newCachedThreadPool();
    private static Set<String> names = Collections.synchronizedSet(new HashSet<>());
    private static Set<PrintWriter> outputs = Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {
        // Ctrl+C 시 종료
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            POOL.shutdown();
        }));
//
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                //블로킹, 연결 요청 시 수락
                Socket socket = serverSocket.accept();
                //Runnable 객체 생성
                ClientHandler clientHandler = new ClientHandler(socket);
                //스로드 풀에 제출
                POOL.submit(clientHandler);
            }
        } catch (Exception e) {
            //예외 발생 시
            System.out.println(e);
            POOL.shutdown();
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                    BufferedReader in = new BufferedReader(
                            new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter out = new PrintWriter(
                            new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)
            ) {
                outputs.add(out);
                String readMsg;
                String nick = null;

                while (true) {
                    readMsg = in.readLine();
                    if (detect_name(readMsg)) {
                        out.println(readMsg);
                        nick = readMsg.split(" ")[1];
                        names.add(nick);
                        System.out.println(nick + " joined");
                        break;
                    } else if (readMsg.equals("N")) {
                        break;
                    } else {
                        System.out.println("[서버] ERR 닉네임 등록 오류");
                        out.println("ERR 닉네임 등록 오류");
                    }
                }

                if (nick != null) {
                    while (true) {
                        readMsg = in.readLine();
                        switch (readMsg) {
                            case "/who" -> {
                                out.println("Users " + names.toString());
                            }
                            case "/quit" -> {
                                out.println("exit");
                                names.remove(nick);
                                outputs.remove(out);
                                System.out.println(nick + " left");
                            }
                            default -> {
                                System.out.printf("[%s] %s \n", nick, readMsg);
                                printMsgs(nick, readMsg);
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("[Server] Client" + " I/O error: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException ignored) {
                }
                System.out.println("[Server] disconnected.");
            }
        }

        public synchronized boolean detect_name(String name) {
            return (name.split(" ")[0].equalsIgnoreCase("nick")
                    && !(names.contains(name.split(" ")[1])));
        }

        public synchronized void printMsgs(String name, String msg) {
            for (PrintWriter out : outputs) {
                out.printf("[%s] %s \n", name, msg);
            }

        }
    }
}
