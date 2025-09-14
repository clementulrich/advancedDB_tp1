package simpledb.tx.recovery;

import java.util.Iterator;
import simpledb.server.SimpleDB;
import simpledb.file.*;
import simpledb.log.*;

public class PrintLogFile {
   public static void main(String[] args) {
      SimpleDB db = new SimpleDB("txtest", 400, 8);
      FileMgr fm = db.fileMgr();
      LogMgr lm = db.logMgr();
      String filename = "simpledb.log";

      int lastblock = fm.length(filename) - 1;
      BlockId blk = new BlockId(filename, lastblock);
      Page p = new Page(fm.blockSize());
      fm.read(blk, p);
      Iterator<byte[]> iter = lm.iterator();
      while (iter.hasNext()) {
         byte[] bytes = iter.next();
         LogRecord rec = createLogRecord(bytes);
         System.out.println(rec);
      }
   }

   private static LogRecord createLogRecord(byte[] bytes) {
      Page p = new Page(bytes);
      int op = p.getInt(0);
      if (op == LogRecord.CHECKPOINT) 
         return new CheckpointRecord();
      else if (op == LogRecord.START) 
         return new StartRecord(p);
      else if (op == LogRecord.COMMIT) 
         return new CommitRecord(p);
      else if (op == LogRecord.ROLLBACK) 
         return new RollbackRecord(p);
      else if (op == LogRecord.SETINT) 
         return new SetIntRecord(p);
      else //if (op == LogRecord.SETSTRING) 
         return new SetStringRecord(p);
   }
}
