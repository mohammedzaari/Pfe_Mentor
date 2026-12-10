package ma.zaari.med.rag.services;

import org.springframework.core.io.Resource;


public interface IngestionService {
	
	public record Result(String source, int chunks) {    }
	public Result ingest(Resource file);
	public void remove(String source);
}
