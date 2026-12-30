package airlinemanagementsystem;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

class Demo {
 static final File dir=new File("captures");
 static volatile boolean active=true;
 static volatile Throwable problem;
 static void film() {
  try {
   Process encoder=new ProcessBuilder("ffmpeg","-loglevel","error","-y","-f","rawvideo","-pixel_format","bgr24","-video_size","1152x648","-framerate","12","-i","pipe:0","-an","-vcodec","libx264","-preset","veryfast","-threads","3","-crf","13","-pix_fmt","yuv420p","-movflags","+faststart","walkthrough-raw.mp4").redirectError(ProcessBuilder.Redirect.INHERIT).start();
   BufferedImage canvas=new BufferedImage(1152,648,BufferedImage.TYPE_3BYTE_BGR);
   Graphics2D g=canvas.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
   long start=System.nanoTime();int frames=0;
   try(OutputStream out=encoder.getOutputStream()){
    while(active){
     AtomicReference<BufferedImage> buffer=new AtomicReference<>();
     edt(()->buffer.set(shot()));
     BufferedImage image=buffer.get();
     if(image!=null){
      double scale=Math.min(1152.0/image.getWidth(),648.0/image.getHeight());
      int w=(int)Math.round(image.getWidth()*scale),h=(int)Math.round(image.getHeight()*scale);
      g.setColor(new Color(22,38,49));g.fillRect(0,0,1152,648);
      g.drawImage(image,(1152-w)/2,(648-h)/2,w,h,null);
     }
     do {
      out.write(((DataBufferByte)canvas.getRaster().getDataBuffer()).getData());
      frames++;
     }while(frames<(System.nanoTime()-start)*12L/1000000000L);
     long delay=(start+frames*1000000000L/12-System.nanoTime())/1000000;
     if(delay>0) Thread.sleep(delay);
    }
   }
   if(encoder.waitFor()!=0)throw new IOException("encoder failed");
   System.out.println("VIDEO "+frames+" frames");
  }catch(Throwable e){problem=e;e.printStackTrace();}
 }
 static void edt(Runnable r)throws Exception {SwingUtilities.invokeAndWait(r);}
 static int checks=0;
 static void check(boolean ok,String label){
    if(!ok)throw new AssertionError(label);
    checks++;System.out.println("PASS "+label);
 }
 static boolean quick;
 static void pause(long ms)throws Exception{if(!quick)Thread.sleep(ms);}
 static void click(String name)throws Exception{
    edt(()->{
      JButton b=(JButton)Style.controls.get(name);
      if(b==null||!b.isEnabled())throw new AssertionError("Cannot click "+name+" on "+App.current.getTitle());
      b.doClick(quick?0:115);
    });
    pause(300);
 }
 static void type(String name,String s)throws Exception{
    JTextField field=(JTextField)Style.controls.get(name);
    edt(()->{field.requestFocusInWindow();field.setText("");});
    if(quick){edt(()->field.setText(s));return;}
    for(char c:s.toCharArray()){edt(()->field.replaceSelection(""+c));pause(63);}
    pause(150);
 }
 static void still(String name)throws Exception{
    if(quick)return;
    AtomicReference<BufferedImage> buffer=new AtomicReference<>();
    edt(()->buffer.set(shot()));
    ImageIO.write(buffer.get(),"png",new File(dir,name+".png"));
    System.out.println(name);
 }
 static BufferedImage shot(){
   Container c=App.current.getContentPane();
   BufferedImage b=new BufferedImage(1152,648,1);
   Graphics2D g=b.createGraphics();
   g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
   c.paint(g);g.dispose();return b;
 }
 static void hold(String name,int delay)throws Exception{still(name);pause(delay);}
 static void row(int i)throws Exception{
    edt(()->((JTable)Style.controls.get("table")).setRowSelectionInterval(i,i));
 }
 static String randomValue(){return java.util.UUID.randomUUID().toString().replace("-","").substring(0,15);}
 static String staff=randomValue().substring(0,6), secret=randomValue();
 static void run()throws Exception{
    hold("01-Welcome",2450);
    click("Get started");check(App.current instanceof userSelection,"Start opens role selection");
    hold("02-Roles",1460);click("Admin");click("Next");
    check(App.current instanceof AdminLogin,"Admin form");
    if(quick){
        type("Name","Alex");type("Staff ID",staff);type("Password",randomValue());click("Sign in");
        check(App.db==null && App.current instanceof AdminLogin,"incorrect password rejected");
        check(((JPasswordField)Style.controls.get("Password")).getPassword().length==0,"password cleared");
        type("Staff ID",randomValue());type("Password",secret);click("Sign in");
        check(App.db==null,"incorrect staff ID rejected");
    }
    type("Name","Alex");type("Staff ID",staff);type("Password",secret);
    check(Style.controls.get("Staff ID") instanceof JPasswordField &&
          ((JPasswordField)Style.controls.get("Password")).getEchoChar()!='\0',"staff ID and password masked");
    hold("03-Admin",1550);click("Sign in");
    check(App.current instanceof DashBoard,"Dashboard");
    hold("04-Dashboard",2250);click("Customers");
    check(App.current instanceof CustomerManagement,"Customers");
    pause(750);type("Full name","Zara Noor");type("Email address","zara@example.com");
    type("Phone number","000 000 0104");type("Address","Lahore");pause(490);
    click("Add customer");check(App.db.customers.getRowCount()==4 && App.customer==3,"customer add");
    hold("05-Customer",1660);
    type("Address","Lahore City");click("Update");
    check("Lahore City".equals(App.db.customers.getValueAt(3,3)),"original update handler");
    hold("06-Update",1220);click("Next: Flights");
    check(App.current instanceof FlightManagement,"customer to flight");
    type("Flight number","PF 404");type("Origin","Lahore");type("Destination","Skardu");
    type("Departure (YYYY-MM-DD HH:mm)",java.time.LocalDate.now().plusDays(12)+" 09:15");
    type("Fare (PKR)","24500");pause(340);click("Add flight");
    check(App.flight==3 && App.db.flights.getRowCount()==4,"flight add");
    hold("07-Flight",1740);
    if(quick){
      click("Back");check(App.customer==3 && App.current instanceof CustomerManagement,"Back restores customer");
      click("Next: Flights");check(App.flight==3,"Next restores flight");
    }
    click("Next: Book flight");
    check(App.current instanceof Booking,"Booking form");
    check(((JComboBox<?>)Style.controls.get("Flight")).getSelectedIndex()==3 &&
          ((JComboBox<?>)Style.controls.get("Passenger")).getSelectedIndex()==3,"passenger and flight carried forward");
    if(quick){
      click("Back");check(App.current instanceof FlightManagement,"Booking returns to flights");
      click("Next: Book flight");click("Confirm booking");check(App.db.bookings.getRowCount()==2,"seat required");
    }
    pause(1000);click("3A");hold("08-Booking",1750);click("Confirm booking");
    check(App.db.taken("PF 404","3A")&&App.db.b(2,5).equals("Pending"),"seat saved");
    hold("09-Bookings",2150);click("Next: Payment");pause(790);
    edt(()->((JComboBox<?>)Style.controls.get("Payment method")).setSelectedItem("Card"));
    hold("10-Payment",1580);click("Record payment");
    check(App.db.b(2,5).equals("Paid") && !Style.controls.get("Record payment").isEnabled(),"payment recorded once");
    hold("11-Recorded",2110);click("Back");
    check(!Style.controls.get("Cancel booking").isEnabled(),"paid bookings protected");
    pause(720);row(1);pause(1020);click("Cancel booking");check(!App.db.taken("PF 202","4C"),"cancel releases seat");
    hold("12-Cancellation",1530);click("Back");
    check(App.current instanceof DashBoard,"return to dashboard");
    hold("13-Summary",1760);
    Records saved=LocalProfile.open(App.folder,"Admin","Alex",staff,secret.toCharArray(),false);
    check(java.util.Arrays.equals(saved.counts(),new int[]{4,4,2,0}),"saved file reloads");
    if(quick){
      click("Book a flight");edt(()->((JComboBox<?>)Style.controls.get("Flight")).setSelectedIndex(3));
      check(!Style.controls.get("3A").isEnabled(),"booked seat blocked");click("Back");
      click("Payments");check(App.current instanceof App.Payment,"dashboard payments");
      click("Finish");click("Bookings");check(App.current instanceof App.Bookings,"dashboard bookings");
      click("New booking");click("Back");
      for(boolean air:new boolean[]{false,true}){
        click(air?"Flights":"Customers");row(3);click("Delete");
        var model=air?App.db.flights:App.db.customers;
        check(model.getRowCount()==4,"protect referenced data "+air);
        click(air?"Add flight":"Add customer");
        check(model.getRowCount()==4,"duplicate blocked "+air);
        type(air?"Flight number":"Email address",air?"PF 990":"other@example.com");
        click(air?"Add flight":"Add customer");
        check(model.getRowCount()==5,"added test row "+air);
        type(air?"Fare (PKR)":"Address",air?"19500":"Quetta");click("Update");
        check((air?"19500":"Quetta").equals(model.getValueAt(4,air?4:3)),"edit test row "+air);
        type(air?"Search by route or flight":"Search by customer details",air?"990":"other@");click("Search");
        check(((JTable)Style.controls.get("table")).getRowCount()==1,"search "+air);
        row(0);
        if(!air){
            String first=App.db.name(0);
            type("Address","Multan");click("Update");
            check("Multan".equals(model.getValueAt(4,3)) && "Lahore".equals(model.getValueAt(0,3)),"update filtered customer");
            type("Search by customer details","other@");click("Search");row(0);
            click("Delete");
            check(first.equals(App.db.name(0)) && Records.find(model,1,"other@example.com")==-1,
                  "deleted only the filtered customer");
        }else click("Delete");
        check(model.getRowCount()==4,"delete filtered row "+air);
        click("Clear");click(air?"Dashboard":"Back");
      }
    }
    if(quick){
        click("Bookings");check(App.current instanceof App.Bookings,"booking history after filtered edit and delete");click("Back");
        click("Payments");check(App.current instanceof App.Payment,"payment history after filtered edit and delete");click("Finish");
    }
    if(!quick) {
        String[] labels={"Book a flight","Customers","Flights","Bookings","Payments","Log out"};
        String[] back={"Back","Back","Dashboard","Back","Finish"};
        Class<?>[] pages={Booking.class,CustomerManagement.class,FlightManagement.class,App.Bookings.class,App.Payment.class,Welcome.class};
        for(int i=0;i<labels.length;i++){
            Walk.open(labels[i],pages[i]);
            pause(i==5?1700:2350);
            if(i<5){Walk.open(back[i],DashBoard.class);pause(560);}
        }
    } else click("Log out");
    check(App.current instanceof Welcome,"logout");
 }
 public static void main(String[] args)throws Exception{
    quick=args.length>0;
    dir.mkdirs();
    UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
    App.folder=Files.createTempDirectory("flight-test");
    Path testFolder=App.folder;
    LocalProfile.open(App.folder,"Admin","Alex",staff,secret.toCharArray(),true);
    String stored=new String(Files.readAllBytes(LocalProfile.file(App.folder,"Admin")),java.nio.charset.StandardCharsets.ISO_8859_1);
    check(!stored.contains(secret)&&!stored.contains(staff)&&!stored.contains("amina@example.com"),"no readable credentials or passenger data");
    if(!quick)for(String role:new String[]{"Customer","Pilot","Crew manager"}){
        LocalProfile.open(App.folder,role,"Test",role.equals("Customer")?"test@example.com":"",randomValue().toCharArray(),true);
    }
    edt(()->App.go("welcome"));
    Thread t=new Thread(Demo::film);
    if(!quick)t.start();
    try{
        run();
        if(!quick){active=false;t.join();if(problem!=null)throw new RuntimeException(problem);}
        check(App.db==null,"logout drops record access");
        click("Get started");
        for(String role:new String[]{"Customer","Pilot","Crew manager"}){
            click(role);click("Next");
            check(App.current instanceof Customerlogin || App.current instanceof Login,"Role "+role);
            if(quick){
                click("Create profile");check(App.db==null,"empty credentials blocked");
                type("Name","Test");
                if(role.equals("Customer"))type("Email","test@example.com");
                String pass=randomValue();
                type("New password",pass);type("Confirm password",randomValue());click("Create profile");
                check(App.db==null,"mismatch rejected");
                type("New password",pass);type("Confirm password",pass);click("Create profile");
                check(App.current instanceof DashBoard,"Created "+role);
                check(App.db.customers.getRowCount()==3,"isolated "+role);
                click("Log out");click("Get started");click(role);click("Next");
                type("Name","Test");
                if(role.equals("Customer"))type("Email","test@example.com");
                type("Password",pass);click("Sign in");
                check(App.current instanceof DashBoard,"Signed in "+role);
                click("Log out");click("Get started");
            }else{
                still(role.replace(" ","-")+"-login");click("Back");
            }
        }
        if(quick){
            Files.delete(LocalProfile.file(App.folder,"Admin"));
            click("Admin");click("Next");type("Name","Test");type("Staff ID",staff);
            type("New password",secret);type("Confirm password",secret);click("Create profile");
            check(App.current instanceof DashBoard,"Admin setup");
        }else{
            App.folder=Files.createTempDirectory("new-profile");
            click("Admin");click("Next");still("00-Setup");
        }
        for(String role:new String[]{"Customer","Admin","Pilot","Crew manager"})
            Files.deleteIfExists(LocalProfile.file(testFolder,role));
        Files.deleteIfExists(testFolder);
        if(!quick)Files.deleteIfExists(App.folder);
        System.out.println("TOTAL "+checks);
    }finally{
        active=false;t.join();edt(()->{for(Window w:Window.getWindows())w.dispose();});
    }
 }
}
