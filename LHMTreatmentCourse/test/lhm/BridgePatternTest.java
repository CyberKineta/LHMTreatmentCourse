package lhm;

import java.nio.charset.StandardCharsets;
import java.util.List;
import lhm.bridge.CancellationLetter;
import lhm.bridge.CourseChangeSummary;
import lhm.bridge.CourseDocument;
import lhm.bridge.DocumentFormat;
import lhm.bridge.EdmsArchiveFormat;
import lhm.bridge.PdfFormat;
import lhm.bridge.RestartConfirmation;
import lhm.bridge.WebPortalFormat;
import lhm.model.RestartRequest;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

/** Document types (abstraction) and formats (implementor) vary independently. */
public class BridgePatternTest {
    private TestData data;

    @Before
    public void setUp() {
        data = new TestData();
        data.system.cancelCourse(TestData.ID, data.client, "Pain <worse> & travelling");
    }

    private static String text(byte[] content) {
        return new String(content, StandardCharsets.UTF_8);
    }

    @Test
    public void everyDocumentWorksWithEveryFormat() {
        DocumentFormat[] formats = {new PdfFormat(), new WebPortalFormat(), new EdmsArchiveFormat()};
        String[] starts = {"[PDF DOCUMENT]", "<html>", "EDMS_ARCHIVE|"};
        for (int i = 0; i < formats.length; i++) {
            CourseDocument[] documents = {
                new CancellationLetter(data.course, formats[i]),
                new RestartConfirmation(data.course, formats[i]),
                new CourseChangeSummary(data.course, formats[i])};
            String[] titles = {"Cancellation Letter", "Restart Confirmation", "Change History Summary"};
            for (int j = 0; j < documents.length; j++) {
                String content = text(documents[j].produce());
                assertTrue(content, content.startsWith(starts[i]));
                assertTrue(content, content.contains(titles[j]));
            }
        }
    }

    @Test
    public void newFormatNeedsNoChangeToTheDocuments() {
        DocumentFormat upperCase = new DocumentFormat() {
            @Override
            public byte[] render(String title, List<String> sections) {
                return title.toUpperCase().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String fileType() {
                return "TXT";
            }
        };
        CourseDocument letter = new CancellationLetter(data.course, upperCase);
        assertTrue(text(letter.produce()).contains("CANCELLATION LETTER"));
        assertEquals("TXT", letter.getFormatType());
    }

    @Test
    public void webFormatEscapesHtml() {
        String page = text(data.documents.produce("CANCEL", data.course, "WEB"));
        assertTrue(page, page.contains("Pain &lt;worse&gt; &amp; travelling"));
    }

    @Test
    public void cancelAndRestartAreArchivedInTheEdms() {
        RestartRequest request = data.system.restartCourse(TestData.ID, data.client);
        data.system.takePayment(request.getRequestId(), request.getFee(), "CARD");
        List<byte[]> archive = data.documents.getArchive();
        assertEquals(2, archive.size());
        assertTrue(text(archive.get(0)).contains("Cancellation Letter"));
        assertTrue(text(archive.get(1)).contains("Restart Confirmation"));
    }
}
