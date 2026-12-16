package itmo.soa.lab.adapter.util.command.executor;

import itmo.soa.lab.adapter.util.command.type.Command;

public interface CommandExecutor<T> {
    T execute(Command command, String[] args);
}
