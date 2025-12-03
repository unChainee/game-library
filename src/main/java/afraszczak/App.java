package afraszczak;

import afraszczak.repository.GameRepository;
import afraszczak.service.GameLibraryService;
import afraszczak.ui.GameLibraryUI;

public class App
{
    public static void main(String[] args) {

        GameRepository repository = new GameRepository();
        GameLibraryService service = new GameLibraryService(repository);

        new GameLibraryUI(service);
    }
}
