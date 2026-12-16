package itmo.soa.lab.adapter.util.command.executor;

import itmo.soa.lab.adapter.util.command.type.Command;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class SocketCommandExecutor implements CommandExecutor<List<String>> {

    private String host;

    private Integer port;

    @Override
    public List<String> execute(Command command, String[] args) {
        try (
            Socket socket = new Socket(host, port);
            BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(socket.getOutputStream())
            );
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            )
        ) {
            writer.write(command.getStringValue(args));
            writer.newLine();
            writer.flush();

            List<String> response = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) response.add(line);

            return response;
        } catch (IOException e) {
            throw new RuntimeException("Failed to communicate with HAProxy", e);
        }
    }
}
