package me.omaromar93.akcallersstudioapp.Utilities.Channels;

import me.omaromar93.akcallersstudioapp.Utilities.ServerManager;

import java.util.LinkedList;
import java.util.List;


public final class MessagesManager {

    private static final List<Message> messages = new LinkedList<>();

    public static List<Message> getmessagesByChannelID(final int id) {
        messages.clear();
        final List<String> tempmessages = ServerManager.INSTANCE.getMessages(id);
        try {
            for (final String message : tempmessages) {
                final String[] msg = message.split(",");
                messages.add(new Message(
                        Integer.parseInt(msg[2]),
                        msg[0],
                        Long.parseLong(msg[3]),
                        msg[1],
                        Integer.parseInt(msg[4])
                ));
            }
            return messages;
        } catch (final IndexOutOfBoundsException ignored) {
            return null;
        }
    }

    public static Message getMessageByUniqueID(final int unique_id) {
        for (final Message message : messages)
            if (message.unique_id() == unique_id) {
                return message;
            }
        return null;
    }

    public static Message addNewMessage(final int id, final String username, final long timestamp, final String message, final int unique_id) {
        final Message messagetemp = new Message(id, username, timestamp, message, unique_id);
        messages.add(messagetemp);
        return messagetemp;
    }
}