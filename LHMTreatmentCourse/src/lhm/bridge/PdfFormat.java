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

public class PdfFormat implements DocumentFormat {
    @Override
    public byte[] render(String title, List<String> sections) {
        StringBuilder sb = new StringBuilder();
        sb.append("[PDF DOCUMENT] ").append(title).append("\n");
        sb.append("====================================\n");
        for (String section : sections) {
            sb.append(section).append("\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String fileType() {
        return "PDF";
    }
}