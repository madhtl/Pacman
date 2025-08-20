package view;
import javax.swing.*;

public class JFrameDemo {
	public static void main(String[] args) {
		// run this program on the Event Dispatch Thread (EDT)
		SwingUtilities.invokeLater(new Runnable(){
			@Override
			public void run() {
				MainMenu view = new MainMenu();
				
			}
			
		});
	}

}
