:in
syscall 0 0 0
pop
rsr

:gets
pop
pop
syscall 1 $ $$
rsr

:putchar
pop
syscall 2 $ 0
rsr

:puts
pop
syscall 3 $ 0
rsr

:putd
pop
syscall 4 $ 0
rsr