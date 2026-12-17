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
import lombok.extern.slf4j.Slf4j;

@AllArgsConstructor
@Slf4j
public class SocketCommandExecutor implements CommandExecutor<List<String>> {

    private String host;

    private Integer port;

    @Override
    public List<String> execute(Command command, String[] args) {
        log.info(
            String.format("Executing command %s", command.getStringValue(args))
        );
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
            log.error(
                String.format(
                    "Error during execution of command %s\n%s",
                    command.getStringValue(args),
                    e.getMessage()
                )
            );
            throw new RuntimeException("Failed to communicate with HAProxy", e);
        }
    }
}
