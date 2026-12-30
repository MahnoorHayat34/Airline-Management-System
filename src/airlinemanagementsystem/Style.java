package airlinemanagementsystem;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.*;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.*;
import java.util.function.Consumer;

class Style {
    static final Color INK=new Color(0x102E4B), BLUE=new Color(0x075B70), TEAL=new Color(0x006B67),
        SUB=new Color(0x405971), LINE=new Color(0x9CB5C5), SOFT=new Color(0xE2EFF4),
        WHITE=Color.WHITE, RED=new Color(0x9B3340);
    static final Map<String,BufferedImage> photos=new HashMap<>();
    static final Map<String,JComponent> controls=new LinkedHashMap<>();
    static JLabel message;
    static Font font(int size, boolean bold){return new Font(bold?"Segoe UI Semibold":"Segoe UI",Font.PLAIN,size);}
    static <T extends JComponent>T put(Container panel,T item,int x,int y,int w,int h){
        item.setBounds(x,y,w,h);panel.add(item);return item;
    }
    static <T extends JComponent>T named(T c,String id){c.setName(id);controls.put(id,c);return c;}
    static JLabel text(Container p,JLabel l,String t,int x,int y,int w,int size,Color ink,boolean bold) {
        l.setText(t);l.setBorder(null);l.setOpaque(false);l.setForeground(ink);l.setFont(size>=26?new Font("Segoe UI",Font.BOLD,size):font(size,bold));
        return put(p,l,x,y,w,size+15);
    }
    static JLabel text(Container p,String t,int x,int y,int w,int size,Color ink,boolean bold){
        return text(p,new JLabel(),t,x,y,w,size,ink,bold);
    }
    static void band(JPanel box,String label,int x,int y){
        JPanel mark=put(box,new JPanel(),x,y+12,26,3);
        mark.setBackground(TEAL);
        text(box,label,x+36,y-1,340,14,TEAL,true);
    }
    static JPanel card(Container p,int x,int y,int w,int h){
        JPanel c=new JPanel(null){
            protected void paintComponent(Graphics g){
                Graphics2D a=(Graphics2D)g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                a.setColor(new Color(0,26,49,45));a.fillRoundRect(0,4,getWidth(),getHeight()-4,24,24);
                a.setColor(getWidth()>900?new Color(247,251,253,249):new Color(248,251,253,251));
                a.fillRoundRect(0,0,getWidth(),getHeight()-4,24,24);a.dispose();
            }
        };
        c.setOpaque(false);return put(p,c,x,y,w,h);
    }
    static class Photo extends JPanel {
        final BufferedImage image;
        Photo(String name){
            super(null);
            image=photos.computeIfAbsent(name,n->{
                try {return ImageIO.read(new File("images/"+n+"Photo.png"));}
                catch(Exception e){throw new IllegalStateException("Cannot load "+n,e);}
            });
            setPreferredSize(new Dimension(1152,648));
        }
        public void paint(Graphics g){
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            super.paint(a);a.dispose();
        }
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            a.drawImage(image,0,0,getWidth(),getHeight(),null);a.dispose();
        }
    }
    static Photo background(JFrame f,String title,String image) {
        controls.clear();message=null;
        f.setAlwaysOnTop(false); f.setResizable(false);
        f.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        f.setTitle("Airline Management System   |   "+title);
        Photo p=new Photo(image);f.setContentPane(p);
        return p;
    }
    static class ActionUI extends BasicButtonUI {
        public void paint(Graphics g,JComponent c){
            JButton b=(JButton)c;
            Graphics2D a=(Graphics2D)g.create();
            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            Color col=b.getBackground();
            a.setColor(!b.isEnabled()?new Color(0xBCCAD4):b.getModel().isPressed()?col.darker():
                b.getModel().isRollover()?(col.equals(SOFT)?new Color(0xC7E6E8):col.darker()):col);
            a.fillRoundRect(0,0,b.getWidth(),b.getHeight(),13,13);
            if(b.hasFocus()){
                a.setColor(b.getForeground());a.drawRoundRect(3,3,b.getWidth()-7,b.getHeight()-7,10,10);
            }
            a.dispose();super.paint(g,c);
        }
        protected void paintText(Graphics g,AbstractButton b,Rectangle t,String s){
            ((Graphics2D)g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(b.isEnabled()?b.getForeground():SUB);
            g.drawString(s,t.x,t.y+g.getFontMetrics().getAscent());
        }
    }
    static JButton button(Container p,JButton b,String t,int x,int y,int w,int h,Color bg,Runnable action){
        if(action!=null) {
            for(var old:b.getActionListeners())b.removeActionListener(old);
            b.addActionListener(e->attempt(action));
        }
        b.setUI(new ActionUI());b.setText(t);b.setFont(font(17,true));
        b.setOpaque(false);b.setContentAreaFilled(false);b.setBorder(new EmptyBorder(0,0,0,0));
        b.setMargin(new Insets(0,0,0,0));b.setRolloverEnabled(true);
        b.setBackground(bg);b.setForeground(bg.equals(SOFT)?INK:WHITE);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return named(put(p,b,x,y,w,h),t);
    }
    static JButton button(Container p,String t,int x,int y,int w,Color bg,Runnable r){
        return button(p,new JButton(),t,x,y,w,42,bg,r);
    }
    static void attempt(Runnable r) {
        try {r.run();}catch(IllegalArgumentException|IllegalStateException ex){
            if(message!=null){message.setForeground(RED);message.setText(ex.getMessage());}
            else JOptionPane.showMessageDialog(null,ex.getMessage());
        }
    }
    static void note(Container p,int x,int y,int w,String t) {
        message=text(p,t,x,y,w,14,SUB,false);
    }
    static void success(String t){message.setForeground(TEAL);message.setText(t);}
    static <T extends JComponent>T entry(Container p,T c,String name,int x,int y,int w) {
        JLabel l=text(p,name,x,y,w,15,INK,true);l.setLabelFor(c);
        c.setBackground(WHITE);c.setForeground(INK);c.setFont(font(17,false));
        if(c instanceof JTextField field) {
            if(field instanceof JPasswordField pwd) {
                pwd.setUI(new javax.swing.plaf.basic.BasicPasswordFieldUI());
                pwd.setEchoChar('\u2022');
            } else field.setUI(new javax.swing.plaf.basic.BasicTextFieldUI());
            field.setCaretColor(TEAL);
            field.setSelectedTextColor(WHITE);field.setSelectionColor(BLUE);
            field.setOpaque(false);
            field.setBorder(new EmptyBorder(1,13,1,11){
                public void paintBorder(Component b, Graphics g, int x0,int y0,int w,int h) {
                    Graphics2D a=(Graphics2D)g.create();
                    a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    a.setColor(b.hasFocus()?TEAL:LINE);
                    a.setStroke(new BasicStroke(b.hasFocus()?2f:1f));
                    a.drawRoundRect(1,1,w-3,h-3,14,14);a.dispose();
                }
            });
            field.addFocusListener(new java.awt.event.FocusAdapter(){
                public void focusGained(java.awt.event.FocusEvent e){field.repaint();}
                public void focusLost(java.awt.event.FocusEvent e){field.repaint();}
            });
            JPanel under=new JPanel(){
                protected void paintComponent(Graphics g){
                    Graphics2D a=(Graphics2D)g.create();
                    a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    a.setColor(WHITE);a.fillRoundRect(1,1,getWidth()-2,getHeight()-2,14,14);a.dispose();
                }
            };
            under.setOpaque(false);
            named(put(p,c,x,y+31,w,40),name);
            put(p,under,x,y+31,w,40);
            return c;
        }
        if(c instanceof JComboBox<?> choice){
            choice.setUI(new javax.swing.plaf.basic.BasicComboBoxUI(){
                protected JButton createArrowButton(){
                    JButton button=new JButton(){
                        protected void paintComponent(Graphics g){
                            Graphics2D a=(Graphics2D)g.create();
                            a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                            a.setColor(INK);a.setStroke(new BasicStroke(1.8f));
                            int x=getWidth()/2,y=getHeight()/2;
                            a.drawLine(x-5,y-2,x,y+3);a.drawLine(x,y+3,x+5,y-2);a.dispose();
                        }
                    };
                    button.setFocusable(false);button.setBorder(null);button.setOpaque(false);
                    return button;
                }
                public void paintCurrentValueBackground(Graphics g,Rectangle r,boolean focus){}
            });
            choice.setRenderer(new DefaultListCellRenderer(){
                public Component getListCellRendererComponent(JList<?> list,Object value,int i,boolean sel,boolean focus){
                    super.getListCellRendererComponent(list,value,i,sel,false);
                    setFont(font(16,false));setForeground(INK);
                    setBorder(new EmptyBorder(4,10,4,3));
                    setBackground(sel&&i>=0?SOFT:WHITE);return this;
                }
            });
            c.setOpaque(false);
            c.setBorder(new EmptyBorder(1,2,1,1){
                public void paintBorder(Component item,Graphics g,int x0,int y0,int w,int h){
                    Graphics2D a=(Graphics2D)g.create();
                    a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    a.setColor(item.hasFocus()?TEAL:LINE);
                    a.drawRoundRect(1,1,w-3,h-3,14,14);a.dispose();
                }
            });
            named(put(p,c,x,y+31,w,40),name);
            JPanel fill=new JPanel(){
                protected void paintComponent(Graphics g){
                    g.setColor(WHITE);g.fillRoundRect(1,1,getWidth()-2,getHeight()-2,14,14);
                }
            };
            fill.setOpaque(false);put(p,fill,x,y+31,w,40);
            return c;
        }
        c.setBorder(new LineBorder(LINE));
        return named(put(p,c,x,y+31,w,40),name);
    }
    static JTable table(Container p,JTable t,DefaultTableModel model,int x,int y,int w,int h,int... widths) {
        t.setUI(new javax.swing.plaf.basic.BasicTableUI());
        t.setModel(model);t.setDefaultEditor(Object.class,null);t.setRowHeight(36);t.setFont(font(15,false));
        t.setShowGrid(false);t.setIntercellSpacing(new Dimension(0,0));t.setBackground(WHITE);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);t.setSelectionBackground(new Color(0xC4EAE6));
        t.setSelectionForeground(INK);t.setForeground(INK);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(w,36));
        for(int i=0;i<widths.length;i++)t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        t.getTableHeader().setDefaultRenderer((tab,v,s,f,r,c)->{
            JLabel l=new JLabel(v.toString());l.setBorder(new EmptyBorder(0,10,0,0));l.setOpaque(true);
            l.setBackground(INK);l.setFont(font(14,true));l.setForeground(WHITE);return l;
        });
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tt,Object v,boolean sel,boolean foc,int r,int c){
                super.getTableCellRendererComponent(tt,v,sel,false,r,c);setBorder(new EmptyBorder(0,10,0,2));
                setBackground(sel?tt.getSelectionBackground():r%2==0?WHITE:new Color(0xF1F6FA));
                setToolTipText(String.valueOf(v));return this;
            }
        });
        JScrollPane sc=put(p,new JScrollPane(t),x,y,w,h);
        sc.setBorder(new LineBorder(LINE));sc.getViewport().setBackground(WHITE);
        return named(t,"table");
    }
}
