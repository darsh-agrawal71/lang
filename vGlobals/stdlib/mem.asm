:malloc
    pop @X ; size
    syscall 11 @X 0
    rsr

:free
    pop @X ;ptr
    pop @Y ;len
    syscall 12 @X @Y
    rsr

:is_free
    pop @X ;ptr
    isnan @x
    rsr