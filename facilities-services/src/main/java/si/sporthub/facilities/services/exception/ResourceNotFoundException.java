package si.sporthub.facilities.services.exception;

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String e){
        super(e);
    }
}
