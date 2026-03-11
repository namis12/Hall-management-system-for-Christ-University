import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.text.SimpleDateFormat;

class Hall{
    String name;
    int capacity;

    Hall(String n,int c){
        name=n;
        capacity=c;
    }
}

class Event{
    String eventName;
    String hall;
    String date;
    String start;
    String end;

    Event(String e,String h,String d,String s,String en){
        eventName=e;
        hall=h;
        date=d;
        start=s;
        end=en;
    }
}

public class EventHallSystemGUI extends JFrame{

    CardLayout cardLayout=new CardLayout();
    JPanel mainPanel=new JPanel(cardLayout);

    ArrayList<Event> events=new ArrayList<>();

    Hall halls[]={
            new Hall("Main Audi",800),
            new Hall("KE Audi",500),
            new Hall("Skyview Hall",400),
            new Hall("Campus View Hall",400),
            new Hall("Assembly Hall",150),
            new Hall("Panel Room",150),
            new Hall("Mini Audi",100),
            new Hall("R&D Hall",200)
    };

    Color primary=new Color(0,102,153);

    public EventHallSystemGUI(){

        setTitle("Christ (Deemed to be University) - Central Campus | Event Hall Management");
        setSize(800,550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        mainPanel.add(dashboard(),"dashboard");
        mainPanel.add(bookPanel(),"book");
        mainPanel.add(viewHallPanel(),"view");
        mainPanel.add(availabilityPanel(),"availability");
        mainPanel.add(schedulePanel(),"schedule");

        add(mainPanel);
        setVisible(true);
    }

    int convertTo24(String time)
    {
        String parts[]=time.split(" ");
        int hour=Integer.parseInt(parts[0]);
        String ampm=parts[1];

        if(ampm.equals("PM") && hour!=12)
            hour+=12;

        if(ampm.equals("AM") && hour==12)
            hour=0;

        return hour;
    }

    JButton createButton(String text)
    {
        JButton b=new JButton(text);
        b.setPreferredSize(new Dimension(230,60));
        b.setBackground(primary);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Arial",Font.BOLD,18));
        b.setFocusPainted(false);
        return b;
    }

    JPanel dashboard(){

        JPanel panel=new JPanel(new BorderLayout());

        ImageIcon logoIcon=new ImageIcon("christ_logo.png");
        Image img = logoIcon.getImage().getScaledInstance(300, -1, Image.SCALE_SMOOTH);
        JLabel logoLabel=new JLabel(new ImageIcon(img));
        logoLabel.setHorizontalAlignment(JLabel.CENTER);

        panel.add(logoLabel,BorderLayout.NORTH);

        JLabel title=new JLabel(
        "Christ (Deemed to be University) - Central Campus Event Hall Management",
        JLabel.CENTER);

        title.setFont(new Font("Arial",Font.BOLD,20));
        panel.add(title,BorderLayout.CENTER);

        JPanel buttons=new JPanel(new GridLayout(2,2,40,40));
        buttons.setBorder(BorderFactory.createEmptyBorder(100,120,100,120));

        JButton book=createButton("Book Hall");
        JButton view=createButton("View Halls");
        JButton avail=createButton("Check Availability");
        JButton schedule=createButton("View Schedule");

        buttons.add(book);
        buttons.add(view);
        buttons.add(avail);
        buttons.add(schedule);

        panel.add(buttons,BorderLayout.SOUTH);

        book.addActionListener(e->cardLayout.show(mainPanel,"book"));
        view.addActionListener(e->cardLayout.show(mainPanel,"view"));
        avail.addActionListener(e->cardLayout.show(mainPanel,"availability"));
        schedule.addActionListener(e->cardLayout.show(mainPanel,"schedule"));

        return panel;
    }

    JPanel bookPanel(){

        JPanel panel=new JPanel(new GridLayout(6,2,10,10));
        panel.setBorder(BorderFactory.createEmptyBorder(40,80,40,80));

        JTextField eventField=new JTextField();

        JComboBox<String> hallBox=new JComboBox<>();
        for(Hall h:halls)
            hallBox.addItem(h.name);

        JSpinner dateSpinner=new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner,"dd/MM/yyyy"));

        String hrs[]={"1","2","3","4","5","6","7","8","9","10","11","12"};
        String ampm[]={"AM","PM"};

        JPanel startPanel=new JPanel();
        JComboBox<String> startHour=new JComboBox<>(hrs);
        JComboBox<String> startAP=new JComboBox<>(ampm);
        startPanel.add(startHour);
        startPanel.add(startAP);

        JPanel endPanel=new JPanel();
        JComboBox<String> endHour=new JComboBox<>(hrs);
        JComboBox<String> endAP=new JComboBox<>(ampm);
        endPanel.add(endHour);
        endPanel.add(endAP);

        JButton book=createButton("Book Event");
        JButton back=createButton("Back");

        panel.add(new JLabel("Event Name"));
        panel.add(eventField);

        panel.add(new JLabel("Hall"));
        panel.add(hallBox);

        panel.add(new JLabel("Date"));
        panel.add(dateSpinner);

        panel.add(new JLabel("Start Time"));
        panel.add(startPanel);

        panel.add(new JLabel("End Time"));
        panel.add(endPanel);

        panel.add(book);
        panel.add(back);

        book.addActionListener(e->{

            SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yyyy");
            String date=sdf.format((Date)dateSpinner.getValue());

            String start=startHour.getSelectedItem()+" "+startAP.getSelectedItem();
            String end=endHour.getSelectedItem()+" "+endAP.getSelectedItem();

            String hall=hallBox.getSelectedItem().toString();

            int newStart=convertTo24(start);
            int newEnd=convertTo24(end);

            for(Event ev:events){

                if(ev.hall.equals(hall) && ev.date.equals(date)){

                    int evStart=convertTo24(ev.start);
                    int evEnd=convertTo24(ev.end);

                    if(newStart<evEnd && newEnd>evStart){

                        JOptionPane.showMessageDialog(
                        this,
                        "Hall already booked during this time!",
                        "Booking Conflict",
                        JOptionPane.ERROR_MESSAGE);

                        return;
                    }
                }
            }

            events.add(new Event(
            eventField.getText(),
            hall,
            date,
            start,
            end));

            JOptionPane.showMessageDialog(this,"Hall booked successfully!");

            eventField.setText("");
            hallBox.setSelectedIndex(0);
            startHour.setSelectedIndex(0);
            startAP.setSelectedIndex(0);
            endHour.setSelectedIndex(0);
            endAP.setSelectedIndex(0);

        });

        back.addActionListener(e->cardLayout.show(mainPanel,"dashboard"));

        return panel;
    }

    JPanel viewHallPanel(){

        JPanel panel=new JPanel(new BorderLayout());

        JTextArea area=new JTextArea();

        String text="Event Halls and Seating Capacity\n\n";

        for(Hall h:halls)
            text+=h.name+" - "+h.capacity+" seats\n";

        area.setText(text);

        panel.add(new JScrollPane(area),BorderLayout.CENTER);

        JButton back=createButton("Back");
        panel.add(back,BorderLayout.SOUTH);

        back.addActionListener(e->cardLayout.show(mainPanel,"dashboard"));

        return panel;
    }

    JPanel availabilityPanel(){

        JPanel panel=new JPanel(new BorderLayout());

        JPanel top=new JPanel(new GridLayout(3,2));

        JSpinner date=new JSpinner(new SpinnerDateModel());
        date.setEditor(new JSpinner.DateEditor(date,"dd/MM/yyyy"));

        String hrs[]={"1","2","3","4","5","6","7","8","9","10","11","12"};
        String ampm[]={"AM","PM"};

        JPanel startPanel=new JPanel();
        JComboBox<String> startHour=new JComboBox<>(hrs);
        JComboBox<String> startAP=new JComboBox<>(ampm);
        startPanel.add(startHour);
        startPanel.add(startAP);

        JPanel endPanel=new JPanel();
        JComboBox<String> endHour=new JComboBox<>(hrs);
        JComboBox<String> endAP=new JComboBox<>(ampm);
        endPanel.add(endHour);
        endPanel.add(endAP);

        top.add(new JLabel("Date"));
        top.add(date);

        top.add(new JLabel("Start Time"));
        top.add(startPanel);

        top.add(new JLabel("End Time"));
        top.add(endPanel);

        JTextArea result=new JTextArea();

        JButton check=createButton("Check Availability");
        JButton back=createButton("Back");

        JPanel bottom=new JPanel();
        bottom.add(check);
        bottom.add(back);

        panel.add(top,BorderLayout.NORTH);
        panel.add(new JScrollPane(result),BorderLayout.CENTER);
        panel.add(bottom,BorderLayout.SOUTH);

        check.addActionListener(e->{

            SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yyyy");
            String selectedDate=sdf.format((Date)date.getValue());

            String start=startHour.getSelectedItem()+" "+startAP.getSelectedItem();
            String end=endHour.getSelectedItem()+" "+endAP.getSelectedItem();

            int s=convertTo24(start);
            int en=convertTo24(end);

            String output="Available Halls\n\n";

            for(Hall h:halls){

                boolean available=true;

                for(Event ev:events){

                    if(ev.hall.equals(h.name) && ev.date.equals(selectedDate)){

                        int evStart=convertTo24(ev.start);
                        int evEnd=convertTo24(ev.end);

                        if(s<evEnd && en>evStart){
                            available=false;
                            break;
                        }
                    }
                }

                if(available)
                    output+=h.name+" ("+h.capacity+" seats)\n";
            }

            result.setText(output);

        });

        back.addActionListener(e->cardLayout.show(mainPanel,"dashboard"));

        return panel;
    }

    JPanel schedulePanel(){

        JPanel panel=new JPanel(new BorderLayout());

        JComboBox<String> hallBox=new JComboBox<>();
        for(Hall h:halls)
            hallBox.addItem(h.name);

        JSpinner date=new JSpinner(new SpinnerDateModel());
        date.setEditor(new JSpinner.DateEditor(date,"dd/MM/yyyy"));

        JTextArea area=new JTextArea();

        JButton view=createButton("View Schedule");
        JButton back=createButton("Back");

        JPanel top=new JPanel();
        top.add(new JLabel("Hall"));
        top.add(hallBox);
        top.add(new JLabel("Date"));
        top.add(date);
        top.add(view);

        panel.add(top,BorderLayout.NORTH);
        panel.add(new JScrollPane(area),BorderLayout.CENTER);
        panel.add(back,BorderLayout.SOUTH);

        view.addActionListener(e->{

            SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yyyy");
            String selectedDate=sdf.format((Date)date.getValue());

            String hall=hallBox.getSelectedItem().toString();

            String text="Schedule for "+hall+"\nDate: "+selectedDate+"\n\n";

            for(Event ev:events){

                if(ev.hall.equals(hall) && ev.date.equals(selectedDate)){
                    text+=ev.start+" - "+ev.end+" : "+ev.eventName+"\n";
                }
            }

            area.setText(text);
        });

        back.addActionListener(e->cardLayout.show(mainPanel,"dashboard"));

        return panel;
    }

    public static void main(String[] args){
        new EventHallSystemGUI();
    }
}