/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package lhm.bridge;

/**
 *
 * @author mohdy
 */
import java.util.List;

public interface DocumentFormat {
    byte[] render(String title, List<String> sections);
    String fileType();
}