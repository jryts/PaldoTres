package com.project.firstgolden.paldotres;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class MyPrintAdapter extends PrintDocumentAdapter {

    private Context context;
    private List<String> data;
    public MyPrintAdapter(Context context, List<String> data) {
        this.context = context;
        this.data = data;
    }
    @Override
    public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes, CancellationSignal cancellationSignal, LayoutResultCallback callback, Bundle extras) {
        if (cancellationSignal.isCanceled()) {
            callback.onLayoutCancelled();
            return;
        }
        PrintDocumentInfo info = new PrintDocumentInfo.Builder("print_output")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build();

        callback.onLayoutFinished(info, true);
    }

    @Override
    public void onWrite(PageRange[] pages, ParcelFileDescriptor destination, CancellationSignal cancellationSignal, WriteResultCallback callback) {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        int x = 50;
        int y = 50;

        // Print each line with different formatting
        // Line 1: Large bold font
        paint.setTextSize(36);
        paint.setFakeBoldText(true);
        canvas.drawText(data.get(0), x, y, paint);
        y += 50;

        // Line 2: Smaller normal font
        paint.setTextSize(24);
        paint.setFakeBoldText(false);
        canvas.drawText(data.get(1), x, y, paint);
        y += 40;

        document.finishPage(page);

        try {
            document.writeTo(new FileOutputStream(destination.getFileDescriptor()));
        } catch (IOException e) {
            callback.onWriteFailed(e.toString());
            return;
        } finally {
            document.close();
        }

    }
}
