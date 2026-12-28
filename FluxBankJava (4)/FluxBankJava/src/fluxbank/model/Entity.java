package fluxbank.model;

import java.io.Serializable;

/** Anything that can be stored in a record file. */
public interface Entity extends Serializable {
    String getKey();
}
