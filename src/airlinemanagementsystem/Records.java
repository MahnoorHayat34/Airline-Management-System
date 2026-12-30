package airlinemanagementsystem;

import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

final class Records {
    final DefaultTableModel customers = model("Name","Email","Phone","Address");
    final DefaultTableModel flights = model("Flight","From","To","Departure","Fare (PKR)");
    final DefaultTableModel bookings = model("Ref","Email","Flight","Seat","Amount","Status","Method");
    final DefaultTableModel[] tables = {customers,flights,bookings};
    private final LocalProfile profile;
    static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(java.time.format.ResolverStyle.STRICT);

    static DefaultTableModel model(String... headers) {
        return new DefaultTableModel(headers,0);
    }

    Records(LocalProfile profile, byte[] data) throws IOException {
        this.profile = profile;
        if (data != null) {
            try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
                if (!"AirlineDesk 1".equals(in.readUTF())) throw new IOException("Unexpected file format");
                for (DefaultTableModel t:tables) {
                    int n=in.readInt();
                    if(n<0 || n>100000) throw new IOException("Invalid row count");
                    for(int i=0;i<n;i++) {
                        String[] values=new String[t.getColumnCount()];
                        for(int c=0;c<values.length;c++) values[c]=in.readUTF();
                        t.addRow(values);
                    }
                }
            } finally { java.util.Arrays.fill(data, (byte)0); }
        } else {
            customers.addRow(new String[]{"Amina Shah","amina@example.com","000 000 0101","Lahore"});
            customers.addRow(new String[]{"Omar Ali","omar@example.com","000 000 0102","Karachi"});
            customers.addRow(new String[]{"Sara Khan","sara@example.com","000 000 0103","Islamabad"});
            LocalDate d=LocalDate.now().plusDays(7);
            flights.addRow(new String[]{"PF 121","Lahore","Karachi",d+" 08:30","18500"});
            flights.addRow(new String[]{"PF 202","Karachi","Islamabad",d.plusDays(1)+" 13:40","22000"});
            flights.addRow(new String[]{"PF 313","Islamabad","Quetta",d.plusDays(2)+" 18:15","16750"});
            bookings.addRow(new String[]{"BK1001","amina@example.com","PF 121","2A","18500","Paid","Cash"});
            bookings.addRow(new String[]{"BK1002","omar@example.com","PF 202","4C","22000","Pending",""});
        }
    }

    void save() {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(bytes)) {
                out.writeUTF("AirlineDesk 1");
                for (DefaultTableModel t : tables) {
                    out.writeInt(t.getRowCount());
                    for(int r=0;r<t.getRowCount();r++)
                        for(int c=0;c<t.getColumnCount();c++) out.writeUTF(value(t,r,c));
                }
            }
            profile.write(bytes.toByteArray());
        } catch(IOException e) {
            throw new IllegalStateException("Changes are in memory only. Check write access to the data folder.");
        }
    }

    static String value(DefaultTableModel t,int row,int col) {
        return t.getValueAt(row,col).toString();
    }
    static int find(DefaultTableModel t,int col,String key) {
        for(int i=0;i<t.getRowCount();i++)
            if(value(t,i,col).equalsIgnoreCase(key)) return i;
        return -1;
    }
    static void require(boolean condition,String message) {
        if(!condition) throw new IllegalArgumentException(message);
    }
    String b(int r,int c) {return value(bookings,r,c);}
    String f(int r,int c) {return value(flights,r,c);}
    String name(int r) { int i=find(customers,1,b(r,1)); return i<0?"Missing customer":value(customers,i,0); }
    String money(String n) {return String.format(Locale.US,"PKR %,d",Integer.parseInt(n));}
    int[] counts() {
        int active=0,pending=0;
        for(int i=0;i<bookings.getRowCount();i++) {
            if(!b(i,5).equals("Cancelled")) active++;
            if(b(i,5).equals("Pending")) pending++;
        }
        return new int[]{customers.getRowCount(),flights.getRowCount(),active,pending};
    }
    boolean taken(String flight,String seat) {
        for(int i=0;i<bookings.getRowCount();i++)
            if(b(i,2).equals(flight) && b(i,3).equals(seat) && !b(i,5).equals("Cancelled")) return true;
        return false;
    }

    int reserve(int passenger,int flight,String seat) {
        require(passenger>=0 && flight>=0,"Choose a passenger and a flight first.");
        require(seat!=null && seat.matches("[1-6][A-D]"),"Choose an available seat.");
        String number=f(flight,0), email=value(customers,passenger,1);
        require(LocalDateTime.parse(f(flight,3),TIME).isAfter(LocalDateTime.now()),"This flight has departed.");
        require(!taken(number,seat),"That seat has already been booked.");
        for(int i=0;i<bookings.getRowCount();i++) {
            if(b(i,1).equals(email) && b(i,2).equals(number) && !b(i,5).equals("Cancelled"))
                throw new IllegalArgumentException("This passenger already has a seat on this flight.");
        }
        int row=bookings.getRowCount();
        String ref="BK"+(1001+row);
        bookings.addRow(new String[]{ref,email,number,seat,f(flight,4),"Pending",""});
        save();
        return row;
    }

    void settle(int row,String method) {
        require(row>=0 && b(row,5).equals("Pending"),"Choose a pending booking.");
        bookings.setValueAt("Paid",row,5);
        bookings.setValueAt(method,row,6);
        save();
    }
    void cancel(int row) {
        require(row>=0 && b(row,5).equals("Pending"),"Only unpaid bookings can be cancelled.");
        bookings.setValueAt("Cancelled",row,5);
        save();
    }
}
