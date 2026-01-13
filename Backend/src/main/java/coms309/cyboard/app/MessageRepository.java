package coms309.cyboard.app;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByUserNameAndRecipientName(String userName, String recipientName);


    List<Message> findByUserName(String userName);


    List<Message> findByRecipientName(String recipientName);


    void deleteByUserNameAndRecipientName(String userName, String recipientName);

}
