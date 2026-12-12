package ma.zaari.med.rag.services;
import java.util.List;
public interface ChatService { record Answer(String answer,List<String> sources){} Answer ask(String question); default Answer ask(String question,List<String> history){return ask(question);} }
