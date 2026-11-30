package com.example.emergencylink.persistence.fake;
import com.example.emergencylink.objects.Coordinate;
import com.example.emergencylink.persistence.interfaces.AddressRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class StubAddressRepository implements AddressRepository {
    private static final String ADDRESSES = "addresses.csv";
    private ArrayList<Coordinate> addressList;


    public StubAddressRepository(){
        addressList = new ArrayList<>();
        setupFakeData();
    }
    @Override
    public Coordinate getByFullAddress(String address) {
        return addressList.stream()
                .filter(e->e.getAddress().equalsIgnoreCase(address))
                .findFirst()
                .orElse(null);
    }

    /**
     *  Returns a list of addresses that match the provided name. I.E. if we type in PORTAGE it will
     *  return all address that contain PORTAGE, up to the provided limit.
     * @param name
     * @param limit
     * @return
     */
    @Override
    public List<Coordinate> searchByAddress(String name, long limit){
        return addressList.stream()
                .filter(e->e.getAddress().toUpperCase().contains(name.toUpperCase()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Setup fake data but it's actually real locations and addresses in the city.
     */
    private void setupFakeData(){
        this.addressList.add(new Coordinate("49.872781685651844",
                "-97.35947782262723","4540 PORTAGE AVE"));
        this.addressList.add( new Coordinate("49.80956997449585",
                "-97.1326844960391", "66 CHANCELLORS CIR"));
        this.addressList.add(new Coordinate("49.88705968505346",
                "-97.13128723420034","1 FORKS MARKET RD"));
        this.addressList.add(new Coordinate("49.892724362938445",
                "-97.14371209729215","300 PORTAGE AVE"));
        this.addressList.add(new Coordinate("49.80767383564212",
                "-97.14308404704656","315 CHANCELLOR MATHESON RD"));
        this.addressList.add(new Coordinate("49.88235436808353", "-97.28400348647132"
                ,"151 GREENWAY CRES E Unit 58"));
        this.addressList.add(new Coordinate("49.92557198793655", "-97.15897132961113"
                ,"917 ABERDEEN AVE"));
        this.addressList.add(new Coordinate("49.83559512924192", "-97.02798425051435"
                ,"22 PINTAIL PT"));
    }
}
