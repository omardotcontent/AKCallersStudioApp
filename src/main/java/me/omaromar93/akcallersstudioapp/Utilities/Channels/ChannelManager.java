package me.omaromar93.akcallersstudioapp.Utilities.Channels;

import me.omaromar93.akcallersstudioapp.Utilities.ServerManager;

import java.util.LinkedList;
import java.util.List;

public final class ChannelManager {
    private static final List<Channel> ClientChannels = new LinkedList<>();
    public static ChannelManager INSTANCE;
    private static final ServerManager sm = ServerManager.INSTANCE;

    public ChannelManager() {
        INSTANCE = this;
    }



    public void createInstanceChannels(final List<String> channelIDs) {
        ClientChannels.clear();
        for (final String id : channelIDs) {
            ClientChannels.add(new Channel(
                    Integer.parseInt(id),
                    (String) sm.sendAndGet("getChannelName " + id),
                    (String) sm.sendAndGet("getChannelDesc " + id),
                    ((String) sm.sendAndGet("getChannelMembers " + id)).split(",")));
        }
    }

    public List<Channel> getClientChannels() {
        return ClientChannels;
    }
}
