:strcpy
pop @X
pop @Y
syscall 8 @Y @X
rsr

:strlen
pop @X
syscall 9 @X 0
rsr
