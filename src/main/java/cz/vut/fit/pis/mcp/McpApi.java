/**
 * 
 */
package cz.vut.fit.pis.mcp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import cz.vut.fit.pis.api.dto.PersonDTO;
import cz.vut.fit.pis.data.Person;
import cz.vut.fit.pis.service.PersonManager;
import io.openliberty.mcp.annotations.Tool;
import io.openliberty.mcp.annotations.Tool.Annotations;
import io.openliberty.mcp.annotations.ToolArg;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * 
 */
@ApplicationScoped
public class McpApi
{
	@Inject
	private PersonManager personMgr; 

	@Tool(description = "List all people in the database",
			annotations = @Annotations(
	                readOnlyHint = true,
	                destructiveHint = false,
	                idempotentHint = true,
	                openWorldHint = true)
		)
    public List<PersonDTO> getPeople() 
    {
    	return personMgr.findAll().stream().map(p -> new PersonDTO(p)).toList();
    }
	
	@Tool(description = "Adds a new person to the database",
			annotations = @Annotations(
	                readOnlyHint = false,
	                destructiveHint = false,
	                idempotentHint = false,
	                openWorldHint = true)
		)
    public String addPerson(
    		@ToolArg(name = "id", description = "Unique ID of the person. Must not collide with any other ID.") long id,
    		@ToolArg(name = "name", description = "First name of the person") String name,
    		@ToolArg(name = "surname", description = "Last name of the person") String surname,
            @ToolArg(name = "born", description = "Birth date of the person (yyyy-MM-dd)") String born) 
    {
    	Person existing = personMgr.find(id);
    	if (existing == null)
    	{
    	    Person p = new Person();
    	    p.setId(id);
    	    p.setName(name);
    	    p.setSurname(surname);
    	    
    	    // Parse and validate the birth date
    	    Date parsedDate;
    	    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
            sdf.setLenient(false);
            try
            {
                parsedDate = sdf.parse(born);
                if (parsedDate.after(new Date()))
                {
                    return "Error: Birth date cannot be in the future";
                }
            }
            catch (Exception e)
            {
                return "Error: Invalid date format. Expected yyyy-MM-dd";
            }
    	    
    	    p.setBorn(parsedDate);
    	    
	    	personMgr.save(p);
	    	return "OK";
    	}
    	else
    	{
    		return "Error: Duplicate ID";
    	}
    }
	
	@Tool(description = "Deletes a person from the database",
			annotations = @Annotations(
	                readOnlyHint = false,
	                destructiveHint = true,
	                idempotentHint = false,
	                openWorldHint = true)
		)
    public String deletePerson(@ToolArg(name = "id", description = "The ID of the person.") long id) 
    {
    	Person p = personMgr.find(id);
    	if (p != null)
    	{
    		personMgr.remove(p);
    		return "OK";
    	}
    	else
    		return "Error: No such person";
    }

}
