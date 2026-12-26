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

public class EdmsArchiveFormat implements DocumentFormat {
    @Override
    public byte[] render(String title, List<String> sections) {
        StringBuilder sb = new StringBuilder();
        sb.append("EDMS_ARCHIVE|TITLE=").append(title);
        for (int i = 0; i < sections.size(); i++) {
            sb.append("|SEC").append(i + 1).append("=").append(sections.get(i));
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String fileType() {
        return "EDMS";
    }
}