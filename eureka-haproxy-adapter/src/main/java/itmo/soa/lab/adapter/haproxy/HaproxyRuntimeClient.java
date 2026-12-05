package itmo.soa.lab.adapter.haproxy;

import org.springframework.stereotype.Component;
import itmo.soa.lab.adapter.config.AdapterProperties;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

@Component
public class HaproxyRuntimeClient {

    private final AdapterProperties properties;

    public HaproxyRuntimeClient(AdapterProperties properties) {
        this.properties = properties;
    }

    public List<String> execute(String command) {

        var haproxy = properties.haproxy();

        try (
                Socket socket = new Socket(
                        haproxy.host(),
                        haproxy.port());

                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(socket.getOutputStream()));

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()))) {
            socket.setSoTimeout(3000);

            writer.write(command);
            writer.newLine();

            // Закрываем CLI-сессию после выполнения команды
            writer.write("quit");
            writer.newLine();
            writer.flush();

            List<String> response = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) {
                response.add(line);
            }

            return response;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Failed to communicate with HAProxy",
                    e);
        }
    }

    public void addServer(String name, String host, int port) {

        String address = host.contains(":")
                ? "[" + host + "]:" + port
                : host + ":" + port;

        String server = properties.haproxy().backend()
                + "/" + name;

        executeChecked("add server " + server + " " + address + " check", "New server registered.");
        executeChecked("enable server " + server, "");
        executeChecked("enable health " + server, "");
    }

    private void executeChecked(String command, String successResponse) {
        String response = String.join("\n", execute(command)).strip();
        if (!response.equals(successResponse)) {
            throw new IllegalStateException("HAProxy command failed: " + command + ". Reply: " + response);
        }
    }

    public void removeServer(String name) {

        String server = properties.haproxy().backend()
                + "/" + name;

        execute("disable server " + server);

        execute(
                "wait 2s srv-removable " + server
                        + "; del server " + server);
    }

    public List<String> getServerNames() {

        List<String> lines = execute("show stat");

        List<String> result = new ArrayList<>();

        int pxnameIndex = 0;
        int svnameIndex = 1;

        for (String line : lines) {

            if (line.startsWith("# pxname,")) {
                String[] header = line.substring(2).split(",");

                for (int i = 0; i < header.length; i++) {
                    if (header[i].equals("pxname"))
                        pxnameIndex = i;
                    if (header[i].equals("svname"))
                        svnameIndex = i;
                }

                continue;
            }

            String[] columns = line.split(",", -1);

            if (columns.length <= Math.max(pxnameIndex, svnameIndex)) {
                continue;
            }

            if (columns[pxnameIndex].equals(properties.haproxy().backend())
                    && !columns[svnameIndex].equals("BACKEND")) {

                result.add(columns[svnameIndex]);
            }
        }

        return result;
    }
}
