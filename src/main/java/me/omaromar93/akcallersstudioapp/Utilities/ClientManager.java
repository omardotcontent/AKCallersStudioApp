package me.omaromar93.akcallersstudioapp.Utilities;

public final class ClientManager {
    public static ClientManager INSTANCE;

    private String displayname,username;

    private Integer currentChannelID;


    public ClientManager() {
        INSTANCE = this;
    }

    public String getDisplayname() {
        return displayname;
    }

    public String getUsername() {
        return username;
    }

    public void setDisplayname(final String displayname) {
        this.displayname = displayname;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public int getCurrentChannelID() {
        return currentChannelID;
    }

    public void setCurrentChannelID(final Integer currentChannelID) {
        this.currentChannelID = currentChannelID;
    }
}
