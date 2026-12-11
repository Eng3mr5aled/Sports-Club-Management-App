package clubhub;

import java.time.LocalDateTime;

/** Contract for domain entities that track when they were created or last modified. */
public interface Timestamped {
    LocalDateTime getLastModified();
}
