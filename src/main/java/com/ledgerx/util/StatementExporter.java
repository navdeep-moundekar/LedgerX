package com.ledgerx.util;
import com.ledgerx.model.Transaction;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
public final class StatementExporter {
    private StatementExporter(){}
    public static Path export(List<Transaction> rows,Path output)throws IOException{
        Path parent=output.toAbsolutePath().getParent();Files.createDirectories(parent);
        try(BufferedWriter out=Files.newBufferedWriter(output,StandardCharsets.UTF_8,StandardOpenOption.CREATE_NEW)){
            out.write("reference,type,from_account,to_account,amount_inr,local_database_time");out.newLine();
            for(Transaction t:rows){out.write(String.join(",",t.reference(),t.type().name(),t.from()==null?"":t.from(),t.to()==null?"":t.to(),t.amount().toPlainString(),t.time().toString()));out.newLine();}
        }return output;
    }
}
