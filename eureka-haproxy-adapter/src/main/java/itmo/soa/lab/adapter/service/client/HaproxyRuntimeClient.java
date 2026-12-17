package itmo.soa.lab.adapter.service.client;

import itmo.soa.lab.adapter.util.command.executor.CommandExecutor;
import itmo.soa.lab.adapter.util.command.executor.SocketCommandExecutor;
import itmo.soa.lab.adapter.util.command.type.HaproxyCommand;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class HaproxyRuntimeClient {

    String host;

    Integer port;

    String backend;

    CommandExecutor<List<String>> commandExecutor;

    public HaproxyRuntimeClient(
        @Value("${adapter.haproxy.host}") String host,
        @Value("${adapter.haproxy.port}") Integer port,
        @Value("${adapter.haproxy.backend}") String backend
    ) {
        this.host = host;
        this.port = port;
        this.backend = backend;
        commandExecutor = new SocketCommandExecutor(host, port);
    }

    public void addServer(String name, String host, int port) {
        String address = String.format("%s:%d", host, port);
        String server = String.format("%s/%s", backend, name);

        log.info(
            String.format("Adding server %s with address %s", server, address)
        );

        commandExecutor.execute(HaproxyCommand.ADD_SERVER, new String[] {
            server,
            address,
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
