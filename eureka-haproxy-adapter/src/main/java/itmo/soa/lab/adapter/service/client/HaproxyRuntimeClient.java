package itmo.soa.lab.adapter.service.client;

import itmo.soa.lab.adapter.util.command.executor.CommandExecutor;
import itmo.soa.lab.adapter.util.command.executor.SocketCommandExecutor;
import itmo.soa.lab.adapter.util.command.type.HaproxyCommand;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class HaproxyRuntimeClient {

    @Value("${adapter.haproxy.host}")
    String host;

    @Value("${adapter.haproxy.port}")
    Integer port;

    @Value("${adapter.haproxy.backend}")
    String backend;

    CommandExecutor<List<String>> commandExecutor;

    public HaproxyRuntimeClient() {
        commandExecutor = new SocketCommandExecutor(host, port);
    }

    // public List<String> execute(String command) {
    //     try (
    //         Socket socket = new Socket(host, port);
    //         BufferedWriter writer = new BufferedWriter(
    //             new OutputStreamWriter(socket.getOutputStream())
    //         );
    //         BufferedReader reader = new BufferedReader(
    //             new InputStreamReader(socket.getInputStream())
    //         )
    //     ) {
    //         socket.setSoTimeout(3000);

    //         writer.write(command);
    //         writer.newLine();

    //         writer.write("quit");
    //         writer.newLine();
    //         writer.flush();

    //         List<String> response = new ArrayList<>();
    //         String line;

    //         while ((line = reader.readLine()) != null) response.add(line);

    //         return response;
    //     } catch (IOException e) {
    //         throw new RuntimeException("Failed to communicate with HAProxy", e);
    //     }
    // }

    public void addServer(String name, String host, int port) {
        String address = String.format("%s:%d", host, port);
        String server = String.format("%s/%s", backend, name);

        commandExecutor.execute(HaproxyCommand.ADD_SERVER, new String[] {
            address,
            server,
        });
        commandExecutor.execute(HaproxyCommand.ENABLE, new String[] {
            "server",
            server,
        });
        commandExecutor.execute(HaproxyCommand.ENABLE, new String[] {
            "health",
            server,
        });
    }

    // private void executeChecked(String command, String successResponse) {
    //     String response = String.join("\n", execute(command)).strip();
    //     if (!response.equals(successResponse)) {
    //         throw new IllegalStateException(
    //             "HAProxy command failed: " + command + ". Reply: " + response
    //         );
    //     }
    // }

    public void removeServer(String name) {
        String server = String.format("%s/%s", backend, name);

        commandExecutor.execute(HaproxyCommand.DISABLE_SERVER, new String[] {
            server,
            server,
            server,
        });
    }

    public List<String> getServerNames() {
        List<String> lines = commandExecutor.execute(
            HaproxyCommand.SHOW_STAT,
            new String[] {}
        );

        lines = lines.subList(1, lines.size());

        List<String> result = new ArrayList<>();

        int pxnameIndex = 0;
        int svnameIndex = 1;

        for (String line : lines) {
            String[] columns = line.split(",");

            if (columns.length <= Math.max(pxnameIndex, svnameIndex)) continue;

            if (
                columns[pxnameIndex].equals(backend) &&
                !columns[svnameIndex].equals("BACKEND")
            ) result.add(columns[svnameIndex]);
        }

        return result;
    }
}
