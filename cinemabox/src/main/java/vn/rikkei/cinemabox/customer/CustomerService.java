package vn.rikkei.cinemabox.customer;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.*;

@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public CustomerResponse getById(Long id) {
        return CustomerResponse.from(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kh?ng t?m th?y kh?ch h?ng id=" + id)));
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest req) {
        Customer customer = new Customer();
        customer.setFullName(req.fullName());
        customer.setEmail(req.email());
        customer.setPhone(req.phone());
        customer.setMemberLevel(req.memberLevel() == null ? "STANDARD" : req.memberLevel());
        return CustomerResponse.from(repository.saveAndFlush(customer));
    }

    public PageResponse<CustomerResponse> list(int page, int size) {
        if (page < 0 || size < 1 || size > 20) {
            throw new IllegalArgumentException("page >= 0, size t? 1 ??n 20");
        }
        return PageResponse.from(repository.findAll(PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")))).map(CustomerResponse::from));
    }
}
