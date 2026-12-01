package cn.full.cloud.framework.web.core.filter;

import cn.full.cloud.framework.common.util.servlet.ServletUtils;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;

/**
 *  Request Body 缓存 Wrapper
 *
 * @author 芋道源码
 */
public class CacheRequestBodyWrapper extends HttpServletRequestWrapper {

    /**
     * 原始请求，用于首次读取 body
     */
    private final HttpServletRequest request;

    /**
     * 缓存的内容，按需读取
     */
    private byte[] body;

    public CacheRequestBodyWrapper(HttpServletRequest request) {
        super(request);
        this.request = request;
    }

    private byte[] getBodyBytes() {
        if (body == null) {
            byte[] bytes = ServletUtils.getBodyBytes(request);
            body = bytes != null ? bytes : new byte[0];
        }
        return body;
    }

    @Override
    public BufferedReader getReader() {
        return new BufferedReader(new InputStreamReader(this.getInputStream()));
    }

    @Override
    public int getContentLength() {
        if (body != null) {
            return body.length;
        }
        long contentLength = super.getContentLengthLong();
        return contentLength >= 0 && contentLength <= Integer.MAX_VALUE ? (int) contentLength : -1;
    }

    @Override
    public long getContentLengthLong() {
        if (body != null) {
            return body.length;
        }
        return super.getContentLengthLong();
    }

    @Override
    public ServletInputStream getInputStream() {
        final ByteArrayInputStream inputStream = new ByteArrayInputStream(getBodyBytes());
        // 返回 ServletInputStream
        return new ServletInputStream() {

            @Override
            public int read() {
                return inputStream.read();
            }

            @Override
            public boolean isFinished() {
                return false;
            }

            @Override
            public boolean isReady() {
                return false;
            }

            @Override
            public void setReadListener(ReadListener readListener) {}

            @Override
            public int available() {
                return getBodyBytes().length;
            }

        };
    }

}
