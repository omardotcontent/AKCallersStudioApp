
package me.omaromar93.akcallersstudioapp.Utilities;

import java.io.Serializable;

public record FileTransfer(int id, int unique_id, String fileName, byte[] fileBytes) implements Serializable {


}