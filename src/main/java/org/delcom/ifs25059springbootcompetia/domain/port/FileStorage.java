package org.delcom.ifs25059springbootcompetia.domain.port;

import java.io.InputStream;

public interface FileStorage {
    String store(InputStream input, String originalFilename, String contentType);
}
