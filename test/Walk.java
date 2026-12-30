package airlinemanagementsystem;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.nio.file.*;
import static airlinemanagementsystem.Demo.*;
class Walk {
    static JButton target;
    static void event(int what){
        JButton b=target;
        boolean down=what==MouseEvent.MOUSE_PRESSED;
        b.dispatchEvent(new MouseEvent(b,what,System.currentTimeMillis(),down?MouseEvent.BUTTON1_DOWN_MASK:0,
                  b.getWidth()-21,b.getHeight()/2,1,false,what==MouseEvent.MOUSE_ENTERED?0:1));
    }
    static void open(String label,Class<?> destination)throws Exception{
        edt(()->{
            target=(JButton)Style.controls.get(label);
            if(target==null||!target.isEnabled()||!target.isShowing())throw new AssertionError(label);
            target.requestFocusInWindow();
            event(MouseEvent.MOUSE_ENTERED);
        });
        Thread.sleep(350);
        edt(()->{
            event(MouseEvent.MOUSE_PRESSED);
            check(target.getModel().isPressed()&&target.getModel().isArmed(),label+" pressed");
            target.repaint();
        });
        Thread.sleep(810);
        edt(()->{
            event(MouseEvent.MOUSE_RELEASED);
            check(destination.isInstance(App.current),label+" -> "+App.current.getTitle());
        });
        Thread.sleep(400);
    }
}
