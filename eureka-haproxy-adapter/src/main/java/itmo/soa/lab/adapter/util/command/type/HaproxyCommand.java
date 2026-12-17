package itmo.soa.lab.adapter.util.command.type;

public enum HaproxyCommand implements Command {
    ADD_SERVER("add server %s %s check"),
    SHOW_STAT("show stat"),
    ENABLE("enable %s %s"),
    DISABLE_SERVER(
        "disable server %s; wait 2s srv-removable %s; del server %s"
    );

    private String format;

    private HaproxyCommand(String format) {
        this.format = format;
    }

    @Override
    public String getStringValue(String[] args) {
        return String.format(this.format, (Object[]) args);
    }
}
