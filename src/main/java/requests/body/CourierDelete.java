package requests.body;

public class CourierDelete {
    private String id;

public CourierDelete (String id){
    this.id=id;
}
public CourierDelete(){

}
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
