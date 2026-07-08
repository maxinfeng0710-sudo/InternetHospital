package com.zeroy.huamei.hospital.doctor.util.pdf;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.draw.LineSeparator;

public class DiagonalLineSeparator extends LineSeparator {

    private float angle;

    public DiagonalLineSeparator(float angle) {
        this.angle = angle;
    }

    @Override
    public void draw(PdfContentByte canvas, float llx, float lly, float urx, float ury, float y) {
        canvas.setLineWidth(1f);
        canvas.setColorStroke(new BaseColor(192, 192, 192));
        float xOffset = (float) (Math.cos(Math.toRadians(angle)) * (urx - llx));
        float yOffset = (float) (Math.sin(Math.toRadians(angle)) * (urx - llx));
        canvas.moveTo(llx, lly);
        canvas.lineTo(llx + xOffset, lly + yOffset);
        canvas.stroke();
    }
}
