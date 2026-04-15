package domain.entities;

import java.io.Serializable;

public interface Entity extends Serializable {
    int getId();
    String toString();
    boolean equals(Object o);
}
