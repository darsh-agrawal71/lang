:in
    syscall 0 0 0
rsr

:gets
    pop @X
    pop @Y
    syscall 1 @Y @X
rsr

:putc
    pop @X
    syscall 2 @X 0
rsr

:puts
    pop @X
    syscall 3 @X 0
rsr

:putd
    pop @X
    syscall 4 @X 0
rsr

:getc
    syscall 23 0 0
rsr

:putint
    pop @X ; n
    syscall 25 @X 0
rsr

:putintf
    pop @X ; radix
    pop @Y ; n
    syscall 26 @Y @X
rsr