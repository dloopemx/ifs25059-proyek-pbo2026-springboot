package org.delcom.ifs25059springbootcompetia.support;

import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/** Simple MultipartFile double; {@code failOnRead} makes getInputStream() throw IOException. */
public class FakeMultipartFile implements MultipartFile {
    private final String originalFilename;
    private final String contentType;
    private final byte[] content;
    private final long reportedSize;
    private final boolean failOnRead;

    public FakeMultipartFile(String originalFilename, String contentType, byte[] content) {
        this(originalFilename, contentType, content, content.length, false);
    }

    public FakeMultipartFile(String originalFilename, String contentType, byte[] content, long reportedSize, boolean failOnRead) {
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.content = content;
        this.reportedSize = reportedSize;
        this.failOnRead = failOnRead;
    }

    @Override public String getName() { return "file"; }
    @Override public String getOriginalFilename() { return originalFilename; }
    @Override public String getContentType() { return contentType; }
    @Override public boolean isEmpty() { return reportedSize == 0; }
    @Override public long getSize() { return reportedSize; }
    @Override public byte[] getBytes() { return content.clone(); }
    @Override public InputStream getInputStream() throws IOException {
        if (failOnRead) throw new IOException("stream broken");
        return new ByteArrayInputStream(content);
    }
    @Override public void transferTo(File dest) { throw new UnsupportedOperationException(); }
}
