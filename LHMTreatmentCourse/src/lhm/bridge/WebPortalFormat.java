/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.bridge;

/**
 *
 * @author mohdy
 */
import java.nio.charset.StandardCharsets;
import java.util.List;

public class WebPortalFormat implements DocumentFormat {
    @Override
    public byte[] render(String title, List<String> sections) {
        StringBuilder sb = new StringBuilder();
        sb.append("<html><body><h1>").append(escape(title)).append("</h1>");
        for (String section : sections) {
            sb.append("<p>").append(escape(section)).append("</p>");
        }
        sb.append("</body></html>");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // A reason typed by a user must not be read as HTML by the portal
    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    @Override
    public String fileType() {
        return "HTML";
    }
}