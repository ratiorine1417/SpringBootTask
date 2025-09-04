package com.rookies4.springboottask.service;

import com.rookies4.springboottask.controller.dto.BookDTO;
import com.rookies4.springboottask.controller.dto.PublisherDTO;
import com.rookies4.springboottask.entity.Book;
import com.rookies4.springboottask.entity.Publisher;
import com.rookies4.springboottask.exception.BusinessException;
import com.rookies4.springboottask.exception.ErrorCode;
import com.rookies4.springboottask.repository.BookRepository;
import com.rookies4.springboottask.repository.PublisherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublisherService {

    private final BookRepository bookRepository;
    private final PublisherRepository publisherRepository;

    public List<PublisherDTO.SimpleResponse> getAllPublishers() {
        return publisherRepository.findAll()
                .stream()
//                .map(PublisherDTO.SimpleResponse::fromEntityWithCount)
                .map(publisher -> PublisherDTO.SimpleResponse.fromEntityWithCount(
                        publisher,
                        (long) publisher.getBooks().size())
                )
                .toList();
    }

    public PublisherDTO.Response getPublisherById(Long id) {
        Publisher publisher = publisherRepository.findByIdWithBooks(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "id", id));
        return PublisherDTO.Response.fromEntity(publisher);
    }

    public PublisherDTO.Response getPublisherByName(String name) {
        Publisher publisher = publisherRepository.findByName(name)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "name", name));
        return PublisherDTO.Response.fromEntity(publisher);
    }

    //출판사별 도서 목록 조회
    public List<BookDTO.Response> getBooksFromPublisherById(Long id) {
        Publisher publisher = publisherRepository.findByIdWithBooks(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "id", id));
        List<Book> publishers = publisher.getBooks();
        return publishers.stream()
                .map(BookDTO.Response::fromEntity)
                .toList();
    }

    @Transactional
    public PublisherDTO.Response createPublisher(PublisherDTO.Request request) {
        if (publisherRepository.existsByName(request.getName())) {
            throw new BusinessException(ErrorCode.PUBLISHER_NAME_DUPLICATE, request.getName());
        }

        Publisher publisher = Publisher.builder()
                .name(request.getName())
                .establishedDate(request.getEstablishedDate())
                .address(request.getAddress())
                .build();

        Publisher savedPublisher = publisherRepository.save(publisher);
        return PublisherDTO.Response.fromEntity(savedPublisher);
    }

    @Transactional
    public PublisherDTO.Response updatePublisher(Long id, PublisherDTO.Request request) {
        Publisher publisher = publisherRepository.findByIdWithBooks(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "id", id));

        //이름 수정 시에만 중복 검사
        if (!publisher.getName().equals(request.getName())) {
            if (publisherRepository.existsByName(request.getName())) {
                throw new BusinessException(ErrorCode.PUBLISHER_NAME_DUPLICATE, request.getName());
            }
            publisher.setName(request.getName());
        }

        publisher.setEstablishedDate(request.getEstablishedDate());
        publisher.setAddress(request.getAddress());

        Publisher updatedPublisher = publisherRepository.save(publisher);
        return PublisherDTO.Response.fromEntity(updatedPublisher);
    }

    @Transactional
    public void deletePublisher(Long id) {
        Publisher publisher = publisherRepository.findByIdWithBooks(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "Publisher", "id", id));
        if (!publisher.getBooks().isEmpty()) {
            throw new BusinessException(ErrorCode.PUBLISHER_HAS_BOOKS, id, (long)publisher.getBooks().size());
        }
        publisherRepository.deleteById(id);
    }

}
