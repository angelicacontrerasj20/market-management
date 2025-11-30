package org.codecraft.model;

public class OcrResult {
    public String text;
    public String debugImageBase64;

    public OcrResult() {
    }

    public OcrResult(String text, String debugImageBase64) {
        this.text = text;
        this.debugImageBase64 = debugImageBase64;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getDebugImageBase64() {
        return debugImageBase64;
    }

    public void setDebugImageBase64(String debugImageBase64) {
        this.debugImageBase64 = debugImageBase64;
    }
}

