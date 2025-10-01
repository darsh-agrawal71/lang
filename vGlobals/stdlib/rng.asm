:random
syscall 5 0 0
rsr

:random_int
pop @X
pop @Y
syscall 6 @Y @X
rsr