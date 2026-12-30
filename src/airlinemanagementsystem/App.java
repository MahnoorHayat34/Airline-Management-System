package airlinemanagementsystem;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.nio.file.*;
import java.time.*;
import java.util.Arrays;
import java.util.regex.Pattern;
import static airlinemanagementsystem.Records.*;

public class App extends Style {
    static Records db;
    static JFrame current;
    static String role="Admin",name="",origin="dashboard";
    static int selected=-1,customer=-1,flight=-1;
    static Path folder=Paths.get(System.getProperty("user.home"),".airline-netbeans","profiles");
    static Runnable loginAction;
    static void submitLogin(){attempt(loginAction);}
    static void reset(){
        customer=flight=selected=-1;origin="dashboard";
    }
    static void go(String page) {
        JFrame old=current;
        if(old!=null) for(JComponent field:controls.values()) if(field instanceof JPasswordField p)p.setText("");
        loginAction=null;
        if(page.equals("welcome")){db=null;name="";reset();}
        if(db==null && !java.util.Set.of("welcome","roles","login").contains(page))
            throw new IllegalStateException("Sign in first.");
        if(controls.get("table") instanceof JTable previous){
            previous.setRowSorter(null);
            previous.setModel(new DefaultTableModel());
        }
        current=switch(page){
            case "welcome" -> new Welcome();
            case "roles" -> new userSelection();
            case "login" -> switch(role){
                case "Admin" -> new AdminLogin();
                case "Customer" -> new Customerlogin();
                default -> new Login();
            };
            case "dashboard" -> new DashBoard();
            case "customers" -> new CustomerManagement();
            case "flights" -> new FlightManagement();
            case "booking" -> new Booking();
            case "bookings" -> new Bookings();
            case "payment" -> new Payment();
            default -> throw new IllegalArgumentException(page);
        };
        current.pack();current.setLocationRelativeTo(null);current.setVisible(true);
        if(old!=null)old.dispose();
    }
    static void welcome(Welcome f,JLabel title,JLabel subtitle,JButton start) {
        Photo p=background(f,"Welcome","Welcome");
        text(p,title,"Airline Management System",0,53,1152,46,INK,true).setHorizontalAlignment(0);
        text(p,subtitle,"Manage passengers, schedule flights and book seats.",0,125,1152,20,INK,false).setHorizontalAlignment(0);
        button(p,start,"Get started",478,188,196,48,INK,null);
        f.getRootPane().setDefaultButton(start);
    }
    static void roles(userSelection f,JLabel heading,JButton admin,JButton customerButton){
        Photo p=background(f,"Choose your role","Login");
        JPanel box=card(p,365,94,422,460);
        band(box,"ACCOUNT",32,24);
        text(box,heading,"Choose your role",32,55,364,30,INK,true);
        String[] options={"Admin","Customer","Pilot","Crew manager"};
        JButton[] buttons={admin,customerButton,new JButton(),new JButton()};
        for(int i=0;i<4;i++){
            String option=options[i];
            JButton b=button(box,buttons[i],option,32,124+57*i,358,46,SOFT,()->{
                role=option;
                for(JButton btn:buttons)styleRole(btn);
            });
            styleRole(b);
        }
        button(box,"Back",32,383,116,SOFT,()->go("welcome"));
        JButton next=button(box,"Next",163,383,227,BLUE,()->go("login"));
        f.getRootPane().setDefaultButton(next);
    }
    static void styleRole(JButton b){
        boolean selected=b.getText().equals(role);
        b.setBackground(selected?TEAL:SOFT);b.setForeground(selected?WHITE:INK);
    }
    static void login(JFrame f,JLabel title,JTextField user,JButton submit,JButton back,JTextField extra){
        boolean setup=Files.notExists(LocalProfile.file(folder,role));
        Photo p=background(f,role+(setup?" setup":" sign in"),"Login");
        boolean admin=role.equals("Admin"),full=extra!=null;
        int offset=(full?80:0)+(setup?80:0);
        int h=376+offset;
        JPanel box=card(p,623,(648-h)/2,444,h);
        band(box,role.toUpperCase(java.util.Locale.ROOT),32,21);
        text(box,title,setup?"Create your profile":"Sign in",32,50,380,30,INK,true);
        entry(box,user,"Name",32,105,380);
        if(full){
            if(admin)extra=new JPasswordField();
            entry(box,extra,admin?"Staff ID":"Email",32,185,380);
        }
        final JTextField identifier=extra;
        int py=full?265:185;
        JPasswordField password=entry(box,new JPasswordField(),setup?"New password":"Password",32,py,380);
        JPasswordField again=setup?entry(box,new JPasswordField(),"Confirm password",32,py+80,380):null;
        note(box,32,h-112,386,setup?"Use at least 12 characters.":"");
        loginAction=()->{
            String text=user.getText().strip();
            require(!text.isEmpty()&&text.length()<=22,"Enter a name up to 22 characters long.");
            String id=full?identifier.getText().strip():"";
            if(full)require(!id.isEmpty() && id.length()<=85,admin?"Enter your staff ID.":"Enter your email address.");
            if(full&&!admin)require(id.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"),"Enter a valid email address.");
            char[] pass=password.getPassword(), confirm=setup?again.getPassword():null;
            try{
                require(pass.length>0,"Enter your password.");
                if(setup){
                    require(pass.length>=12,"Use at least 12 characters.");
                    require(Arrays.equals(pass,confirm),"Passwords do not match. Try again.");
                }
                db=LocalProfile.open(folder,role,text,id,pass,setup);
            }finally{
                Arrays.fill(pass,'\0');password.setText("");
                if(setup){Arrays.fill(confirm,'\0');again.setText("");}
            }
            if(full)identifier.setText("");
            name=text;reset();go("dashboard");
        };
        button(box,back,"Back",32,h-80,114,46,SOFT,()->go("roles"));
        button(box,submit,setup?"Create profile":"Sign in",158,h-80,254,46,BLUE,App::submitLogin);
        f.getRootPane().setDefaultButton(submit);
        if(setup)password.addActionListener(e->again.requestFocusInWindow());
        (setup?again:password).addActionListener(e->submit.doClick());
    }
    static void dashboard(DashBoard f,JLabel title,JButton book,JButton customers,JButton flights,JButton view,JButton pay,JButton logout) {
        Photo p=background(f,"Dashboard","DashBoard");
        JPanel box=card(p,607,42,483,564);
        band(box,role.toUpperCase(java.util.Locale.ROOT),32,24);
        text(box,title,"Dashboard",31,53,415,34,INK,true);
        text(box,"Signed in as "+name,32,107,415,16,SUB,false);
        button(box,book,"Book a flight",32,158,419,48,BLUE,()->{reset();go("booking");});
        JButton[] buttons={customers,flights,view,pay};
        String[] labels={"Customers","Flights","Bookings","Payments"};
        String[] routes={"customers","flights","bookings","payment"};
        int[] counts=db.counts();
        String[] suffix={" profiles"," scheduled"," active"," pending"};
        for(int i=0;i<buttons.length;i++){
            final int index=i;
            JButton b=button(box,buttons[i],labels[i],32,220+i*55,230,43,SOFT,()->{
                reset();go(routes[index]);
            });
            text(box,counts[i]+suffix[i],274,225+i*55,173,15,SUB,false).setHorizontalAlignment(SwingConstants.RIGHT);
        }
        button(box,logout,"Log out",32,477,127,44,SOFT,()->{reset();go("welcome");});

    }
    static JPanel work(JFrame f,JLabel label,String title,String image,String back) {
        Photo p=background(f,title,image);
        JPanel box=card(p,46,43,1060,562);
        button(box,"Back",28,23,91,SOFT,()->go(back));
        text(box,label,title,139,19,566,31,INK,true);
        if(!back.equals("dashboard"))
            button(box,"Dashboard",879,23,152,SOFT,()->{reset();go("dashboard");});
        else text(box,role,730,29,299,15,SUB,true).setHorizontalAlignment(SwingConstants.RIGHT);
        note(box,31,507,997,"");
        return box;
    }

    static void customers(CustomerManagement f,JLabel title,JTextField[] input,JTable table,JButton... actions){
        new Editor(f,title,input,table,actions,false);
    }
    static void flights(FlightManagement f,JLabel title,JTextField[] input,JTable table,JButton... actions){
        new Editor(f,title,input,table,actions,true);
    }

    static class Editor {
        final boolean air;
        final DefaultTableModel model;
        final JTable grid;
        final JTextField[] boxes;
        final JTextField search;
        final CustomerManagement customers;
        final TableRowSorter<DefaultTableModel> sorter;
        final int key;
        Editor(JFrame f,JLabel heading,JTextField[] original,JTable t,JButton[] buttons,boolean isFlight){
            air=isFlight;
            key=air?0:1;
            customers=air?null:(CustomerManagement)f;
            model=air?db.flights:db.customers;
            JPanel panel=work(f,heading,air?"Flight management":"Customer management",
                    air?"FlightManagement":"CustomerManagement",air?"customers":"dashboard");
            boxes=Arrays.copyOf(original,air?5:4);
            if(air)boxes[4]=new JTextField();
            String[] labels=air?new String[]{"Flight number","Origin","Destination","Departure (YYYY-MM-DD HH:mm)","Fare (PKR)"}:
                    new String[]{"Full name","Email address","Phone number","Address"};
            for(int i=0;i<boxes.length;i++)entry(panel,boxes[i],labels[i],32,84+i*(air?81:96),294);
            search=entry(panel,new JTextField(),air?"Search by route or flight":"Search by customer details",355,84,493);
            JButton filter=button(panel,air?buttons[3]:new JButton(),"Search",859,114,172,42,SOFT,this::filter);
            search.addActionListener(e->filter.doClick());
            grid=table(panel,t,model,355,173,676,213,air?new int[]{87,112,125,191,146}:new int[]{141,211,158,153});
            sorter=new TableRowSorter<>(model);
            grid.setRowSorter(sorter);
            grid.getSelectionModel().addListSelectionListener(e->{
                int r=row();
                if(!e.getValueIsAdjusting() && r>=0 && r<model.getRowCount()){
                    for(int c=0;c<boxes.length;c++)boxes[c].setText(value(model,r,c));
                    if(air)flight=r;else customer=r;
                    success("Selected "+value(model,r,0)+". Use Update to save changes.");
                }
            });
            button(panel,buttons[0],air?"Add flight":"Add customer",355,403,181,42,TEAL,()->save(false));
            button(panel,buttons[1],"Update",547,403,145,42,SOFT,()->save(true));
            button(panel,air?new JButton():buttons[3],"Clear",703,403,139,42,SOFT,this::clear);
            button(panel,buttons[2],"Delete",853,403,178,42,SOFT,this::remove).setForeground(RED);
            button(panel,air?"Next: Book flight":"Next: Flights",813,467,218,BLUE,()->{
                if(air){origin="flights";go("booking");}else go("flights");
            });
            message.setBounds(air?354:32,469,air?450:747,36);
            message.setText("Select a row to edit a record.");
            int previous=air?flight:customer;
            if(previous>=0 && previous<model.getRowCount())select(previous);
        }
        int row(){int r=grid.getSelectedRow();return r<0?-1:grid.convertRowIndexToModel(r);}
        void select(int r){
            int view=grid.convertRowIndexToView(r);
            grid.setRowSelectionInterval(view,view);
            grid.scrollRectToVisible(grid.getCellRect(view,0,true));
        }
        void filter(){
            String q=search.getText().strip();
            sorter.setRowFilter(q.isEmpty()?null:RowFilter.regexFilter("(?i)"+Pattern.quote(q)));
            success(grid.getRowCount()+" results. Clear resets the search.");
        }
        void clear(){
            grid.clearSelection();sorter.setRowFilter(null);search.setText("");
            if(air){flight=-1;for(var field:boxes)field.setText("");}
            else {customer=-1;customers.jButton4ActionPerformed(null);}
            success("Ready for a new entry.");
        }
        void save(boolean edit){
            int r=edit?row():-1;
            require(!edit || r>=0,"Select a record first.");
            String[] v=new String[boxes.length];
            for(int i=0;i<v.length;i++){
                v[i]=boxes[i].getText().strip();
                require(!v[i].isEmpty() && v[i].length()<=40,"Fill in each field with 1 to 40 characters.");
            }
            if(air){
                v[0]=v[0].toUpperCase(java.util.Locale.ROOT).replaceAll("\\s+","");
                require(v[0].matches("[A-Z]{2,3}[0-9]{1,4}"),"Use a flight number such as PF 404.");
                v[0]=v[0].replaceFirst("(\\d)"," $1");
                require(!v[1].equalsIgnoreCase(v[2]),"Choose different cities.");
                try{require(LocalDateTime.parse(v[3],TIME).isAfter(LocalDateTime.now()),"Choose a future departure.");}
                catch(java.time.format.DateTimeParseException ex){throw new IllegalArgumentException("Use YYYY-MM-DD HH:mm.");}
                require(v[4].matches("[1-9][0-9]{0,6}"),"Use a positive whole fare in PKR.");
            }else{
                v[1]=v[1].toLowerCase(java.util.Locale.ROOT);
                require(v[1].matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"),"Enter a valid email address.");
                require(v[2].matches("[+0-9 ()-]+") && v[2].replaceAll("\\D","").matches("\\d{7,15}"),"Use 7 to 15 digits for the phone number.");
            }
            int duplicate=find(model,key,v[key]);
            require(duplicate<0||duplicate==r,air?"Flight number already exists.":"Email already exists.");
            if(edit && linked(r)){
                require(value(model,r,key).equals(v[key]),"Keep the identifier linked to existing bookings.");
                if(air) require(db.f(r,1).equals(v[1])&&db.f(r,2).equals(v[2]),"This route already has booking history.");
            }
            for(int i=0;i<v.length;i++)boxes[i].setText(v[i]);
            if(air){
                if(edit)for(int c=0;c<v.length;c++)model.setValueAt(v[c],r,c);
                else model.addRow(v);
            }else if(edit)customers.jButton2ActionPerformed(null);
            else customers.jButton1ActionPerformed(null);
            db.save();
            search.setText("");sorter.setRowFilter(null);
            select(edit?r:model.getRowCount()-1);
            success((air?"Flight ":"Customer ")+(edit?"updated":"saved")+" successfully.");
        }
        boolean linked(int r){return find(db.bookings,air?2:1,value(model,r,key))>=0;}
        void remove(){
            int r=row();
            require(r>=0,"Select a record first.");
            require(!linked(r),"This record has booking history.");
            if(air)model.removeRow(r);else customers.jButton3ActionPerformed(null);
            db.save();clear();success("Record deleted.");
        }
    }

    // The original Booking frame held only a picture. Its reservation controls are new.
    static void booking(Booking f){
        JPanel p=work(f,new JLabel(),"Book a flight","Booking",origin);
        JComboBox<String> person=entry(p,new JComboBox<>(),"Passenger",32,85,398);
        JComboBox<String> route=entry(p,new JComboBox<>(),"Flight",32,174,398);
        for(int r=0;r<db.customers.getRowCount();r++)
            person.addItem(value(db.customers,r,0)+"   /   "+value(db.customers,r,1));
        for(int r=0;r<db.flights.getRowCount();r++)
            route.addItem(db.f(r,0)+"     "+db.f(r,1)+" to "+db.f(r,2));
        if(customer>=0 && customer<person.getItemCount())person.setSelectedIndex(customer);
        if(flight>=0 && flight<route.getItemCount())route.setSelectedIndex(flight);
        person.addActionListener(e->customer=person.getSelectedIndex());
        route.addActionListener(e->flight=route.getSelectedIndex());
        JLabel time=text(p,"",32,266,410,17,SUB,false);
        JLabel fare=text(p,"",32,311,410,27,INK,true);
        text(p,"Select a seat",540,84,310,19,INK,true);
        text(p,"Unavailable seats are grey.",774,88,260,15,SUB,false);
        JLabel choice=text(p,"",540,437,445,18,TEAL,true);
        JButton[] seats=new JButton[24];
        String[] seat={null};
        for(int i=0;i<24;i++){
            String code=(i/4+1)+String.valueOf((char)('A'+i%4));
            JButton s=button(p,new JButton(),code,540+i%4*119+(i%4>=2?27:0),137+(i/4)*49,103,40,SOFT,()->{
                seat[0]=code;
                for(JButton bt:seats){
                    boolean chosen=code.equals(bt.getText());
                    bt.setBackground(chosen?TEAL:SOFT);bt.setForeground(chosen?WHITE:INK);
                }
                choice.setText("Seat "+code+" selected");
            });
            seats[i]=s;
        }
        Runnable refresh=()->{
            int r=route.getSelectedIndex();
            seat[0]=null;choice.setText("No seat selected");
            if(r<0){message.setText("Add a flight first.");return;}
            time.setText("Departure    "+db.f(r,3));
            fare.setText(db.money(db.f(r,4)));
            for(var b:seats){
                b.setEnabled(!db.taken(db.f(r,0),b.getText()));
                b.setBackground(SOFT);b.setForeground(INK);
            }
        };
        route.addActionListener(e->refresh.run());refresh.run();
        button(p,"Confirm booking",32,401,398,BLUE,()->{
            flight=route.getSelectedIndex();customer=person.getSelectedIndex();
            selected=db.reserve(customer,flight,seat[0]);
            origin="dashboard";go("bookings");
        });
        message.setText("Confirming creates a pending reservation. Payment is a separate step.");
    }
    static class Bookings extends JFrame {
        Bookings(){ledger(this,false);}
    }
    static class Payment extends JFrame {
        Payment(){ledger(this,true);}
    }
    static void ledger(JFrame f,boolean pay){
        JPanel p=work(f,new JLabel(),pay?"Payment":"View bookings",pay?"Welcome":"FlightManagement",
                pay?"bookings":"dashboard");
        DefaultTableModel rows=model("Reference","Passenger","Flight","Seat","Fare","Status");
        JTable grid=table(p,new JTable(),rows,30,99,665,258,103,157,87,63,127,115);
        JLabel who=text(p,"",726,99,310,22,INK,true);
        JLabel cities=text(p,"",726,144,308,17,INK,true);
        JLabel details=text(p,"",726,184,307,15,SUB,false);
        JLabel cost=text(p,"",726,232,304,26,TEAL,true);
        JLabel status=text(p,"",726,283,310,16,SUB,true);
        JComboBox<String> method=new JComboBox<>(new String[]{"Cash","Card","Bank transfer"});
        if(pay)entry(p,method,"Payment method",30,373,263);
        JButton action=button(p,pay?"Record payment":"Next: Payment",pay?313:30,403,222,BLUE,()->{
            int row=grid.getSelectedRow();
            require(row>=0,"Choose a booking first.");
            selected=row;
            if(!pay){go("payment");return;}
            db.settle(row,method.getSelectedItem().toString());go("payment");
            success("Payment recorded for "+db.b(row,0)+".");
        });
        JButton cancel=button(p,pay?"Finish":"Cancel booking",pay?553:267,403,185,SOFT,()->{
            if(pay){reset();go("dashboard");return;}
            int row=grid.getSelectedRow();
            db.cancel(row);selected=row;go("bookings");success("Booking cancelled. The seat is available again.");
        });
        if(!pay){
            cancel.setForeground(RED);
            button(p,"New booking",468,403,192,SOFT,()->{reset();go("booking");});
        }
        for(int r=0;r<db.bookings.getRowCount();r++)
            rows.addRow(new String[]{db.b(r,0),db.name(r),db.b(r,2),db.b(r,3),db.money(db.b(r,4)),db.b(r,5)});
        grid.getSelectionModel().addListSelectionListener(e->{
            int r=grid.getSelectedRow();if(r<0)return;
            selected=r;
            int fl=find(db.flights,0,db.b(r,2));
            who.setText(db.name(r));cities.setText(db.f(fl,1)+" to "+db.f(fl,2));
            details.setText(db.f(fl,3)+"    /    Seat "+db.b(r,3));
            cost.setText(db.money(db.b(r,4)));
            String state=db.b(r,5);
            status.setText(db.b(r,0)+"    /    "+state+(state.equals("Paid")?" by "+db.b(r,6).toLowerCase():""));
            boolean pending=state.equals("Pending");
            method.setEnabled(pending);action.setEnabled(pay?pending:!state.equals("Cancelled"));
            cancel.setEnabled(pay||pending);
            if(state.equals("Paid"))method.setSelectedItem(db.b(r,6));
            message.setText(pay?"This updates the booking record without charging a card.":"Select a reservation to check its details. Only pending reservations can be cancelled.");
        });
        int row=selected;
        if(row<0 || row>=rows.getRowCount()){
            row=rows.getRowCount()-1;
            if(pay)for(int i=row;i>=0;i--)if(db.b(i,5).equals("Pending")){row=i;break;}
        }
        if(row>=0){
            grid.setRowSelectionInterval(row,row);grid.scrollRectToVisible(grid.getCellRect(row,0,true));
        }else{action.setEnabled(false);cancel.setEnabled(pay);message.setText("No bookings yet.");}
    }
    public static void main(String[] args){
        System.setProperty("sun.java2d.uiScale","1");
        SwingUtilities.invokeLater(()->{
            try{
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");

                go("welcome");
            }catch(Exception e){e.printStackTrace();JOptionPane.showMessageDialog(null,e.toString());}
        });
    }
}
