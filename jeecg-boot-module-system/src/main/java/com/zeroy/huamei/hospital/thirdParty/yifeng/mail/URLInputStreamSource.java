package com.zeroy.huamei.hospital.thirdParty.yifeng.mail;

import org.springframework.core.io.InputStreamSource;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

public class URLInputStreamSource implements InputStreamSource {
    private final URL url;

    public URLInputStreamSource(URL url) {
        this.url = url;
    }

    @Override
    public InputStream getInputStream() throws IOException {
        // 每次调用都从 URL 中获取一个新的输入流
        return url.openStream();
    }
}
