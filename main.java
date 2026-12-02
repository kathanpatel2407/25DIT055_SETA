
import java.text.DecimalFormat;
class InvalidDurationException extends RuntimeException 
{
    public InvalidDurationException(String message) 
    {
        super(message);
    }
}
class FreezeLimitException extends RuntimeException 
{
    public FreezeLimitException(String message) 
    {
        super(message);
    }
}
interface Freezable 
{
    int MAX_FREEZE_DAYS=30;
    void freeze(int days);
}
abstract class Membership 
{
    private String id;
    private String name;
    private int months;
    private static int membershipCounter = 1001;
    private static DecimalFormat df = new DecimalFormat("'FC'000");

    protected Membership(String name, int months) 
    {
        if(months<1||months>24) 
        {
            throw new InvalidDurationException("Invalid duration:"+months+"(allowed 1 to 24)");
        }
        this.name=name;
        this.months=months;
        this.id=df.format(membershipCounter++);
    }
    public String getId() 
    {
        return id;
    }
    public String getName() 
    {
        return name;
    }

    public int getMonths() 
    {
        return months;
    }
    public abstract String type();
    public abstract double monthlyFee();
    public double totalFee()
    {
        return monthlyFee()*months;
    }
    public String receipt()
    {
        return String.format("%s %s %d Month(s) Rs. %.2f",id, name, months, totalFee());
    }
    public static int getCreated() 
    {
        return membershipCounter-1001;
    }
}
class BasicMembership extends Membership 
{

    public BasicMembership(String name, int months) 
    {
        super(name, months);
    }
    @Override
    public String type() 
    {
        return "BASIC";
    }
    @Override
    public double monthlyFee() 
    {
        return 1000.0;
    }
}
class PremiumMembership extends Membership implements Freezable 
{

    private int frozenDays=0;
    public PremiumMembership(String name,int months) 
    {
        super(name, months);
    }
    @Override
    public String type() 
    {
        return "PREMIUM";
    }
    @Override
    public double monthlyFee()
    {
        return 2500.0;
    }
    @Override
    public void freeze(int days)
    {
        if (days<=0)
        {
            throw new IllegalArgumentException("Days must be positive");
        }

        if(frozenDays+days>MAX_FREEZE_DAYS) 
        {
            throw new FreezeLimitException("Freeze limit exceeded. Only"+(MAX_FREEZE_DAYS-frozenDays)+"day(s) left.");
        }
        frozenDays+=days;
    }
    public int getFrozenDays() 
    {
        return frozenDays;
    }
}
public class main 
{

    public static void main(String[] args) 
    {

        Membership[] memberships=new Membership[4];
        memberships[0]=new BasicMembership("Asha", 3);
        memberships[1]=new BasicMembership("Ravi", 4);
        memberships[2]=new PremiumMembership("Meera", 6);
        memberships[3]=new PremiumMembership("Karan", 12);

        try 
        {
            BasicMembership tina=new BasicMembership("Tina", 0);
        }
        catch(InvalidDurationException e) 
        {
            System.out.println("Rejected:"+e.getMessage());
        }
        for(Membership member:memberships) 
        {
            if(member instanceof Freezable) 
            {
                ((Freezable) member).freeze(10);
            }

            System.out.println(member.receipt());
        }
        System.out.println(
            "Memberships created:"+Membership.getCreated()
        );
        double totalFees = 0;
        for (Membership member:memberships) 
        {
            totalFees+=member.totalFee();
        }
        System.out.printf("Total fees: Rs. %.2f%n", totalFees);
    }
}
