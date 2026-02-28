package me.omaromar93.akcallersstudioapp.Utilities.Channels;



public final class Channel {
    private final int id;
    private final String name;
    private final String description;
    private final String[] usernames;

    public Channel(final int id, final String name, final String description, final String[] usernames) {
        this.id = id;
        this.name = name;
        this.usernames = usernames;
        this.description = description;
    }


    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getID() {
        return id;
    }

    public String[] getUsernames() {
        return usernames;
    }

}
